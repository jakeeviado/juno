/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.juno.core.application.service.transaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.juno.core.application.command.fee.FeeCalculationContext;
import org.juno.core.application.command.transaction.DepositCommand;
import org.juno.core.application.port.in.fee.FeeCalculationUseCase;
import org.juno.core.application.validator.transaction.TransactionValidator;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.exception.transaction.IdempotencyConflictException;
import org.juno.core.domain.port.client.gateway.PaymentGatewayClient;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.mockito.ArgumentCaptor;

class DepositServiceTest {

  private TransactionRepository transactionRepository;
  private TransactionValidator transactionValidator;
  private PaymentGatewayClient paymentGatewayClient;
  private FeeCalculationUseCase feeCalculationUseCase;
  private DepositService useCase;

  @BeforeEach
  void setUp() {
    transactionRepository = mock(TransactionRepository.class);
    transactionValidator = mock(TransactionValidator.class);
    paymentGatewayClient = mock(PaymentGatewayClient.class);
    feeCalculationUseCase = mock(FeeCalculationUseCase.class);

    useCase =
        new DepositService(
            transactionRepository,
            paymentGatewayClient,
            feeCalculationUseCase,
            transactionValidator);

    when(transactionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    when(paymentGatewayClient.getProvider(anyString())).thenReturn(PaymentGatewayProvider.PAYMONGO);
    when(paymentGatewayClient.createPaymentIntent(any(), any(), any())).thenReturn("pm-ref-123");
    when(feeCalculationUseCase.calculateFee(any())).thenReturn(new BigDecimal("15.00"));
  }

  private DepositCommand buildCommand() {
    return new DepositCommand(
        UUID.randomUUID(), new BigDecimal("500.00"), "PHP", UUID.randomUUID().toString(), "GCASH");
  }

  @Test
  void savesTransactionWhenIdempotencyKeyIsNew() {
    useCase.deposit(buildCommand());
    verify(transactionRepository, times(1)).save(any());
  }

  @Test
  void throwsDuplicateExceptionWhenIdempotencyKeyExists() {
    String key = "duplicate-key";
    doThrow(new IdempotencyConflictException())
        .when(transactionValidator)
        .validateIdempotencyKey(key);

    assertThatThrownBy(
            () ->
                useCase.deposit(
                    new DepositCommand(
                        UUID.randomUUID(), new BigDecimal("500.00"), "PHP", key, "GCASH")))
        .isInstanceOf(IdempotencyConflictException.class);

    verify(transactionRepository, never()).save(any());
  }

  @Test
  void exceptionCarriesOriginalTransaction() {
    String key = "duplicate-key";
    Transaction existing = buildTransaction();
    doThrow(new IdempotencyConflictException(existing))
        .when(transactionValidator)
        .validateIdempotencyKey(key);

    assertThatThrownBy(
            () ->
                useCase.deposit(
                    new DepositCommand(
                        UUID.randomUUID(), new BigDecimal("500.00"), "PHP", key, "GCASH")))
        .isInstanceOf(IdempotencyConflictException.class)
        .extracting(ex -> ((IdempotencyConflictException) ex).getOriginalTransaction())
        .isEqualTo(existing);
  }

  @Test
  void savedTransactionHasCorrectType() {
    ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
    useCase.deposit(buildCommand());
    verify(transactionRepository).save(captor.capture());
    assertThat(captor.getValue().getType()).isEqualTo(TransactionType.DEPOSIT);
  }

  @Test
  void savedTransactionHasInitiatedStatus() {
    ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
    useCase.deposit(buildCommand());
    verify(transactionRepository).save(captor.capture());
    assertThat(captor.getValue().getStatus()).isEqualTo(TransactionStatus.INITIATED);
  }

  @Test
  void savedTransactionPreservesAmount() {
    ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
    BigDecimal amount = new BigDecimal("750.00");
    useCase.deposit(
        new DepositCommand(
            UUID.randomUUID(), amount, "PHP", UUID.randomUUID().toString(), "GCASH"));
    verify(transactionRepository).save(captor.capture());
    assertThat(captor.getValue().getAmount()).isEqualByComparingTo(amount);
  }

  @Test
  void savedTransactionHasGatewayReference() {
    ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
    useCase.deposit(buildCommand());
    verify(transactionRepository).save(captor.capture());
    assertThat(captor.getValue().getGatewayReference()).isEqualTo("pm-ref-123");
  }

  @Test
  void savedTransactionHasCalculatedFeeAmountAndGatewayProvider() {
    ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
    useCase.deposit(buildCommand());

    verify(transactionRepository).save(captor.capture());
    Transaction saved = captor.getValue();

    assertThat(saved.getFeeAmount()).isEqualByComparingTo(new BigDecimal("15.00"));
    assertThat(saved.getGatewayProvider()).isEqualTo("paymongo");
  }

  @Test
  void feeCalculationServiceIsCalledWithCorrectContext() {
    ArgumentCaptor<FeeCalculationContext> captor =
        ArgumentCaptor.forClass(FeeCalculationContext.class);
    DepositCommand command = buildCommand();

    useCase.deposit(command);

    verify(feeCalculationUseCase).calculateFee(captor.capture());
    FeeCalculationContext context = captor.getValue();

    assertThat(context.gateway()).isEqualTo(PaymentGatewayProvider.PAYMONGO);
    assertThat(context.paymentMethod()).isEqualTo("GCASH");
    assertThat(context.transactionType()).isEqualTo(TransactionType.DEPOSIT);
    assertThat(context.amount()).isEqualByComparingTo(command.amount());
    assertThat(context.currency()).isEqualTo("PHP");
  }

  @Test
  void validatorIsCalledForValidations() {
    DepositCommand command = buildCommand();
    useCase.deposit(command);

    verify(transactionValidator, times(1)).validateIdempotencyKey(command.idempotencyKey());
    verify(transactionValidator, times(1)).validateWalletActive(command.walletId());
    verify(transactionValidator, times(1)).validatePositiveAmount(command.amount());
    verify(transactionValidator, times(1))
        .validateDepositCoversFee(command.amount(), new BigDecimal("15.00"));
  }

  @Test
  void paymentGatewayIsCalledWithCorrectArguments() {
    BigDecimal amount = new BigDecimal("500.00");
    useCase.deposit(
        new DepositCommand(
            UUID.randomUUID(), amount, "PHP", UUID.randomUUID().toString(), "GCASH"));
    verify(paymentGatewayClient, times(1)).createPaymentIntent(amount, "PHP", "GCASH");
  }

  private Transaction buildTransaction() {
    return Transaction.builder()
        .idempotencyKey("duplicate-key")
        .walletId(UUID.randomUUID())
        .type(TransactionType.DEPOSIT)
        .status(TransactionStatus.INITIATED)
        .amount(new BigDecimal("500.00"))
        .feeAmount(new BigDecimal("15.00"))
        .currency("PHP")
        .gatewayProvider("paymongo")
        .build();
  }
}
