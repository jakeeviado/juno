/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.transaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.juno.core.application.command.fee.FeeCalculationContext;
import org.juno.core.application.command.transaction.WithdrawCommand;
import org.juno.core.application.port.in.fee.FeeCalculationUseCase;
import org.juno.core.application.port.in.transaction.WithdrawalHoldUseCase;
import org.juno.core.application.result.transaction.WithdrawalReservation;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.exception.transaction.IdempotencyConflictException;
import org.juno.core.domain.exception.transaction.InsufficientFundsException;
import org.juno.core.domain.exception.transaction.InvalidAmountException;
import org.juno.core.domain.port.client.gateway.PaymentGatewayClient;
import org.juno.core.domain.validator.transaction.TransactionValidator;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.transaction.support.TransactionSynchronizationManager;

class WithdrawServiceTest {

  private static final BigDecimal FEE = new BigDecimal("15.00");

  private WithdrawalHoldUseCase holds;
  private FeeCalculationUseCase feeCalculationUseCase;
  private PaymentGatewayClient gateway;
  private TransactionValidator validator;
  private WithdrawService useCase;

  private final UUID withdrawalId = UUID.randomUUID();
  private Transaction pending;

  @BeforeEach
  void setUp() {
    holds = mock(WithdrawalHoldUseCase.class);
    feeCalculationUseCase = mock(FeeCalculationUseCase.class);
    gateway = mock(PaymentGatewayClient.class);
    validator = mock(TransactionValidator.class);
    useCase = new WithdrawService(holds, feeCalculationUseCase, gateway, validator);

    pending = withdrawal(TransactionStatus.PENDING, null);
    when(gateway.getProvider(anyString())).thenReturn(PaymentGatewayProvider.PAYMONGO);
    when(feeCalculationUseCase.calculateFee(any())).thenReturn(FEE);
    when(holds.reserve(any(), any(), any())).thenReturn(WithdrawalReservation.created(pending));
    when(gateway.createPaymentIntent(any(), any(), any())).thenReturn("payout-ref-123");
    when(holds.attachGatewayReference(withdrawalId, "payout-ref-123"))
        .thenReturn(withdrawal(TransactionStatus.PENDING, "payout-ref-123"));
  }

  @AfterEach
  void clearTransactionFlag() {
    TransactionSynchronizationManager.setActualTransactionActive(false);
  }

  @Test
  @DisplayName("Reserves first, then calls the gateway, then records the gateway reference")
  void reservesBeforeCallingTheGatewayAndAttachesTheReference() {
    WithdrawCommand command = command("200.00", "key-1");

    Transaction result = useCase.withdraw(command);

    InOrder order = inOrder(holds, gateway);
    order.verify(holds).reserve(eq(command), eq(PaymentGatewayProvider.PAYMONGO), eq(FEE));
    order
        .verify(gateway)
        .createPaymentIntent(command.amount(), command.currency(), command.source());
    order.verify(holds).attachGatewayReference(withdrawalId, "payout-ref-123");
    assertThat(result.getGatewayReference()).isEqualTo("payout-ref-123");
    assertThat(result.getStatus()).isEqualTo(TransactionStatus.PENDING);
  }

  @Test
  @DisplayName("A replayed request returns the original and never calls the gateway again")
  void replayDoesNotTouchTheGateway() {
    Transaction original = withdrawal(TransactionStatus.PENDING, "payout-ref-original");
    when(holds.reserve(any(), any(), any())).thenReturn(WithdrawalReservation.replayOf(original));

    Transaction result = useCase.withdraw(command("200.00", "retry-key"));

    assertThat(result).isSameAs(original);
    verify(gateway, never()).createPaymentIntent(any(), any(), any());
    verify(holds, never()).attachGatewayReference(any(), any());
    verify(holds, never()).release(any());
  }

  @Test
  @DisplayName("If the gateway rejects the payout the hold is released and the error propagates")
  void gatewayFailureReleasesTheHold() {
    RuntimeException boom = new RuntimeException("gateway down");
    when(gateway.createPaymentIntent(any(), any(), any())).thenThrow(boom);

    assertThatThrownBy(() -> useCase.withdraw(command("200.00", "key-2"))).isSameAs(boom);

    verify(holds).release(withdrawalId);
    verify(holds, never()).attachGatewayReference(any(), any());
  }

  @Test
  @DisplayName(
      "If releasing also fails, the gateway error still propagates, with the other attached")
  void failedReleaseKeepsTheOriginalError() {
    RuntimeException gatewayFailure = new RuntimeException("gateway down");
    RuntimeException releaseFailure = new RuntimeException("db down");
    when(gateway.createPaymentIntent(any(), any(), any())).thenThrow(gatewayFailure);
    doThrow(releaseFailure).when(holds).release(withdrawalId);

    assertThatThrownBy(() -> useCase.withdraw(command("200.00", "key-3")))
        .isSameAs(gatewayFailure)
        .hasSuppressedException(releaseFailure);
  }

  @Test
  @DisplayName("Funds problems from the reservation propagate and the gateway is never called")
  void insufficientFundsNeverReachesTheGateway() {
    when(holds.reserve(any(), any(), any())).thenThrow(new InsufficientFundsException());

    assertThatThrownBy(() -> useCase.withdraw(command("200.00", "key-4")))
        .isInstanceOf(InsufficientFundsException.class);

    verify(gateway, never()).createPaymentIntent(any(), any(), any());
  }

  @Test
  @DisplayName("Reusing a key for a different request is a conflict and the gateway is not called")
  void idempotencyConflictPropagates() {
    when(holds.reserve(any(), any(), any()))
        .thenThrow(new IdempotencyConflictException(withdrawal(TransactionStatus.PENDING, "x")));

    assertThatThrownBy(() -> useCase.withdraw(command("200.00", "dup")))
        .isInstanceOf(IdempotencyConflictException.class);

    verify(gateway, never()).createPaymentIntent(any(), any(), any());
  }

  @Test
  @DisplayName("A non-positive amount is rejected before anything is reserved")
  void invalidAmountIsRejectedUpFront() {
    doThrow(new InvalidAmountException()).when(validator).validatePositiveAmount(any());

    assertThatThrownBy(() -> useCase.withdraw(command("0.00", "key-5")))
        .isInstanceOf(InvalidAmountException.class);

    verifyNoInteractions(holds);
  }

  @Test
  @DisplayName("The fee is calculated for this withdrawal's provider, method, type and amount")
  void feeIsCalculatedWithTheWithdrawalContext() {
    WithdrawCommand command = command("200.00", "key-6");
    ArgumentCaptor<FeeCalculationContext> captor =
        ArgumentCaptor.forClass(FeeCalculationContext.class);

    useCase.withdraw(command);

    verify(feeCalculationUseCase).calculateFee(captor.capture());
    FeeCalculationContext context = captor.getValue();
    assertThat(context.gateway()).isEqualTo(PaymentGatewayProvider.PAYMONGO);
    assertThat(context.paymentMethod()).isEqualTo("bank_transfer");
    assertThat(context.transactionType()).isEqualTo(TransactionType.WITHDRAWAL);
    assertThat(context.amount()).isEqualByComparingTo(command.amount());
    assertThat(context.currency()).isEqualTo("PHP");
  }

  @Test
  @DisplayName("Refuses to run inside a caller's transaction, which would hold locks over the call")
  void refusesToRunInsideATransaction() {
    TransactionSynchronizationManager.setActualTransactionActive(true);

    assertThatThrownBy(() -> useCase.withdraw(command("200.00", "key-7")))
        .isInstanceOf(IllegalStateException.class);

    verifyNoInteractions(holds);
    verify(gateway, never()).createPaymentIntent(any(), any(), any());
  }

  private WithdrawCommand command(String amount, String idempotencyKey) {
    return new WithdrawCommand(
        UUID.randomUUID(), new BigDecimal(amount), "PHP", idempotencyKey, "bank_transfer");
  }

  private Transaction withdrawal(TransactionStatus status, String gatewayReference) {
    return Transaction.builder()
        .id(withdrawalId)
        .idempotencyKey("key")
        .walletId(UUID.randomUUID())
        .type(TransactionType.WITHDRAWAL)
        .status(status)
        .amount(new BigDecimal("200.00"))
        .feeAmount(FEE)
        .currency("PHP")
        .gatewayProvider("paymongo")
        .gatewayReference(gatewayReference)
        .build();
  }
}
