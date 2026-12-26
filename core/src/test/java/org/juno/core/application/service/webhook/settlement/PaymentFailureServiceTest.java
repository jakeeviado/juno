/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.webhook.settlement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.juno.core.application.command.webhook.PaymentFailureCommand;
import org.juno.core.application.port.in.transaction.WithdrawalHoldUseCase;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentFailureServiceTest {

  private static final String GATEWAY_REF = "pi_456";

  @Mock private TransactionRepository transactionRepository;
  @Mock private WithdrawalHoldUseCase withdrawalHoldUseCase;

  @InjectMocks private PaymentFailureService service;

  private PaymentFailureCommand command() {
    return new PaymentFailureCommand(GATEWAY_REF);
  }

  private Transaction transaction(TransactionType type, TransactionStatus status) {
    return Transaction.builder()
        .id(UUID.randomUUID())
        .walletId(UUID.randomUUID())
        .type(type)
        .status(status)
        .amount(new BigDecimal("100.00"))
        .feeAmount(new BigDecimal("3.00"))
        .currency("PHP")
        .gatewayReference(GATEWAY_REF)
        .build();
  }

  @Test
  @DisplayName("A failed deposit is marked FAILED and nothing is released")
  void failedDepositIsMarkedFailed() {
    Transaction deposit = transaction(TransactionType.DEPOSIT, TransactionStatus.INITIATED);
    given(transactionRepository.findByGatewayReferenceForUpdate(GATEWAY_REF))
        .willReturn(Optional.of(deposit));

    service.handleFailure(command());

    assertThat(deposit.getStatus()).isEqualTo(TransactionStatus.FAILED);
    then(transactionRepository).should().save(deposit);
    then(withdrawalHoldUseCase).should(never()).release(any());
  }

  @Test
  @DisplayName("A failed withdrawal releases its hold so the funds go back to the wallet")
  void failedWithdrawalReleasesItsHold() {
    Transaction withdrawal = transaction(TransactionType.WITHDRAWAL, TransactionStatus.PENDING);
    given(transactionRepository.findByGatewayReferenceForUpdate(GATEWAY_REF))
        .willReturn(Optional.of(withdrawal));

    service.handleFailure(command());

    then(withdrawalHoldUseCase).should().release(withdrawal.getId());
    // release() owns the status change and the ledger entries
    then(transactionRepository).should(never()).save(any());
  }

  @Test
  @DisplayName("A failure notice for a transaction already in a terminal state does nothing")
  void terminalTransactionsAreSkipped() {
    for (TransactionType type : TransactionType.values()) {
      for (TransactionStatus status :
          new TransactionStatus[] {TransactionStatus.COMPLETED, TransactionStatus.FAILED}) {
        Transaction tx = transaction(type, status);
        given(transactionRepository.findByGatewayReferenceForUpdate(GATEWAY_REF))
            .willReturn(Optional.of(tx));

        service.handleFailure(command());

        assertThat(tx.getStatus()).isEqualTo(status);
      }
    }
    then(withdrawalHoldUseCase).should(never()).release(any());
    then(transactionRepository).should(never()).save(any());
  }

  @Test
  @DisplayName("An unknown gateway reference is reported, not ignored")
  void unknownReferenceThrows() {
    given(transactionRepository.findByGatewayReferenceForUpdate(GATEWAY_REF))
        .willReturn(Optional.empty());

    assertThatThrownBy(() -> service.handleFailure(command()))
        .isInstanceOf(EntityNotFoundException.class);
  }
}
