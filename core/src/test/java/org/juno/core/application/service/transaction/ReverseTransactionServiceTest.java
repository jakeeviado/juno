/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.transaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.transaction.ReverseTransactionCommand;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.application.result.transaction.ReversalTransactionResult;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.exception.transaction.InsufficientFundsException;
import org.juno.core.domain.exception.transaction.TransactionAlreadyReversedException;
import org.juno.core.domain.exception.transaction.TransactionNotCompletedException;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.domain.port.repository.wallet.WalletRepository;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReverseTransactionServiceTest {

  @Mock private TransactionRepository transactionRepository;

  @Mock private LedgerRepository ledgerRepository;

  @Mock private WriteLedgerEntriesUseCase writeLedgerEntriesUseCase;

  @Mock private WalletRepository walletRepository;

  @InjectMocks private ReverseTransactionService reverseTransactionService;

  @Captor private ArgumentCaptor<WriteLedgerEntriesCommand> ledgerCommandCaptor;

  @Captor private ArgumentCaptor<Transaction> transactionCaptor;

  @Nested
  @DisplayName("Successful Reversals")
  class PositiveScenarios {

    @Test
    @DisplayName("Should successfully reverse a completed transaction")
    void reverse_WhenTransactionIsCompleted_ShouldCreateReversalAndLedgerEntries() {
      // Given
      UUID transactionId = UUID.randomUUID();
      UUID sourceWalletId = UUID.randomUUID();
      UUID targetWalletId = UUID.randomUUID();
      BigDecimal amount = new BigDecimal("150.00");
      String currency = "USD";

      Transaction originalTransaction =
          Transaction.builder()
              .id(transactionId)
              .walletId(sourceWalletId)
              .targetWalletId(targetWalletId)
              .amount(amount)
              .currency(currency)
              .status(TransactionStatus.COMPLETED)
              .type(TransactionType.TRANSFER)
              .build();

      UUID reversalId = UUID.randomUUID();
      Transaction mockReversalTransaction =
          Transaction.builder()
              .id(reversalId)
              .walletId(targetWalletId)
              .targetWalletId(sourceWalletId)
              .amount(amount)
              .currency(currency)
              .status(TransactionStatus.COMPLETED)
              .type(TransactionType.REVERSAL)
              .createdAt(Instant.now())
              .build();

      BigDecimal sourceBalance = new BigDecimal("500.00");
      BigDecimal destBalance = new BigDecimal("1000.00");

      ReverseTransactionCommand command = new ReverseTransactionCommand(transactionId);

      given(transactionRepository.findByIdForUpdate(transactionId))
          .willReturn(Optional.of(originalTransaction));
      given(ledgerRepository.computeBalanceByWalletId(targetWalletId)).willReturn(sourceBalance);
      given(ledgerRepository.computeBalanceByWalletId(sourceWalletId)).willReturn(destBalance);
      given(transactionRepository.save(any(Transaction.class)))
          .willReturn(mockReversalTransaction) // First call: save reversal
          .willReturn(originalTransaction); // Second call: save updated original

      // When
      ReversalTransactionResult result = reverseTransactionService.reverse(command);

      // Then
      assertThat(result).isNotNull();
      assertThat(result.reversalTransactionId()).isEqualTo(reversalId);
      assertThat(result.originalTransactionId()).isEqualTo(transactionId);
      assertThat(result.amount()).isEqualTo(amount);
      assertThat(result.currency()).isEqualTo(currency);
      assertThat(result.type()).isEqualTo(TransactionType.REVERSAL);

      // Verify double-entry ledger command execution
      then(writeLedgerEntriesUseCase).should().execute(ledgerCommandCaptor.capture());
      WriteLedgerEntriesCommand ledgerCommand = ledgerCommandCaptor.getValue();
      assertThat(ledgerCommand.transactionId()).isEqualTo(reversalId);
      assertThat(ledgerCommand.sourceWalletId()).isEqualTo(targetWalletId);
      assertThat(ledgerCommand.destWalletId()).isEqualTo(sourceWalletId);
      assertThat(ledgerCommand.amount()).isEqualTo(amount);
      assertThat(ledgerCommand.currency()).isEqualTo(currency);
      assertThat(ledgerCommand.sourceBalance()).isEqualTo(sourceBalance);
      assertThat(ledgerCommand.destBalance()).isEqualTo(destBalance);

      // Verify original transaction was marked as reversed and saved
      assertThat(originalTransaction.getStatus()).isEqualTo(TransactionStatus.REVERSED);
      then(transactionRepository).should().save(originalTransaction);
    }
  }

  @Nested
  @DisplayName("Failure & Validation Scenarios")
  class NegativeScenarios {

    @Test
    @DisplayName("Should throw EntityNotFoundException when transaction does not exist")
    void reverse_WhenTransactionNotFound_ShouldThrowEntityNotFoundException() {
      // Given
      UUID nonExistentId = UUID.randomUUID();
      ReverseTransactionCommand command = new ReverseTransactionCommand(nonExistentId);

      given(transactionRepository.findByIdForUpdate(nonExistentId)).willReturn(Optional.empty());

      // When / Then
      assertThatThrownBy(() -> reverseTransactionService.reverse(command))
          .isInstanceOf(EntityNotFoundException.class);

      verifyNoInteractions(ledgerRepository);
      verifyNoInteractions(writeLedgerEntriesUseCase);
      then(transactionRepository).should(never()).save(any());
    }

    @Test
    @DisplayName(
        "Should throw TransactionAlreadyReversedException when transaction is already REVERSED")
    void reverse_WhenTransactionAlreadyReversed_ShouldThrowException() {
      // Given
      UUID transactionId = UUID.randomUUID();
      Transaction alreadyReversedTransaction =
          Transaction.builder().id(transactionId).status(TransactionStatus.REVERSED).build();

      ReverseTransactionCommand command = new ReverseTransactionCommand(transactionId);

      given(transactionRepository.findByIdForUpdate(transactionId))
          .willReturn(Optional.of(alreadyReversedTransaction));

      // When / Then
      assertThatThrownBy(() -> reverseTransactionService.reverse(command))
          .isInstanceOf(TransactionAlreadyReversedException.class);

      verifyNoInteractions(ledgerRepository);
      verifyNoInteractions(writeLedgerEntriesUseCase);
      then(transactionRepository).should(never()).save(any());
    }

    @Test
    @DisplayName(
        "Should throw TransactionNotCompletedException when transaction status is INITIATED or PENDING")
    void reverse_WhenTransactionNotCompleted_ShouldThrowException() {
      // Given
      UUID transactionId = UUID.randomUUID();
      Transaction pendingTransaction =
          Transaction.builder().id(transactionId).status(TransactionStatus.PENDING).build();

      ReverseTransactionCommand command = new ReverseTransactionCommand(transactionId);

      given(transactionRepository.findByIdForUpdate(transactionId))
          .willReturn(Optional.of(pendingTransaction));

      // When / Then
      assertThatThrownBy(() -> reverseTransactionService.reverse(command))
          .isInstanceOf(TransactionNotCompletedException.class);

      verifyNoInteractions(ledgerRepository);
      verifyNoInteractions(writeLedgerEntriesUseCase);
      then(transactionRepository).should(never()).save(any());
    }
  }

  @Nested
  @DisplayName("Fee handling and balance safety")
  class FeeScenarios {

    private final UUID feeWalletId = UUID.randomUUID();
    private final UUID transactionId = UUID.randomUUID();
    private final UUID senderId = UUID.randomUUID();
    private final UUID receiverId = UUID.randomUUID();
    private ReverseTransactionService service;

    private Transaction completedTransfer(String amount, String fee) {
      return Transaction.builder()
          .id(transactionId)
          .walletId(senderId)
          .targetWalletId(receiverId)
          .amount(new BigDecimal(amount))
          .feeAmount(new BigDecimal(fee))
          .currency("PHP")
          .status(TransactionStatus.COMPLETED)
          .type(TransactionType.TRANSFER)
          .build();
    }

    private void stubOriginal(Transaction original) {
      service =
          new ReverseTransactionService(
              transactionRepository,
              ledgerRepository,
              writeLedgerEntriesUseCase,
              walletRepository,
              feeWalletId);
      given(transactionRepository.findByIdForUpdate(transactionId))
          .willReturn(Optional.of(original));
      lenient()
          .when(transactionRepository.save(any(Transaction.class)))
          .thenAnswer(
              inv -> {
                Transaction t = inv.getArgument(0);
                return t.getId() == null
                    ? Transaction.builder()
                        .id(UUID.randomUUID())
                        .walletId(t.getWalletId())
                        .targetWalletId(t.getTargetWalletId())
                        .amount(t.getAmount())
                        .currency(t.getCurrency())
                        .status(t.getStatus())
                        .type(TransactionType.REVERSAL)
                        .createdAt(Instant.now())
                        .build()
                    : t;
              });
    }

    @Test
    @DisplayName("Should return principal from receiver and fee from fee wallet")
    void reverse_WhenFeeWasCharged_ShouldRefundFeeFromFeeWallet() {
      stubOriginal(completedTransfer("100.00", "5.00"));
      given(ledgerRepository.computeBalanceByWalletId(receiverId))
          .willReturn(new BigDecimal("300.00"));
      given(ledgerRepository.computeBalanceByWalletId(senderId))
          .willReturn(new BigDecimal("50.00"));
      given(ledgerRepository.computeBalanceByWalletId(feeWalletId))
          .willReturn(new BigDecimal("9.00"));

      ReversalTransactionResult result =
          service.reverse(new ReverseTransactionCommand(transactionId));

      // the reversal record reports everything the original sender got back
      assertThat(result.amount()).isEqualByComparingTo("105.00");

      then(writeLedgerEntriesUseCase).should(times(2)).execute(ledgerCommandCaptor.capture());
      WriteLedgerEntriesCommand principal = ledgerCommandCaptor.getAllValues().get(0);
      assertThat(principal.sourceWalletId()).isEqualTo(receiverId);
      assertThat(principal.destWalletId()).isEqualTo(senderId);
      assertThat(principal.amount()).isEqualByComparingTo("100.00");
      assertThat(principal.sourceBalance()).isEqualByComparingTo("300.00");
      assertThat(principal.destBalance()).isEqualByComparingTo("50.00");

      WriteLedgerEntriesCommand fee = ledgerCommandCaptor.getAllValues().get(1);
      assertThat(fee.sourceWalletId()).isEqualTo(feeWalletId);
      assertThat(fee.destWalletId()).isEqualTo(senderId);
      assertThat(fee.amount()).isEqualByComparingTo("5.00");
      assertThat(fee.sourceBalance()).isEqualByComparingTo("9.00");
      // sender's balance chains from the principal credit: 50 + 100
      assertThat(fee.destBalance()).isEqualByComparingTo("150.00");
    }

    @Test
    @DisplayName("Should lock the transaction row and all three wallets")
    void reverse_ShouldLockTransactionAndWallets() {
      stubOriginal(completedTransfer("100.00", "5.00"));
      given(ledgerRepository.computeBalanceByWalletId(any())).willReturn(new BigDecimal("300.00"));

      service.reverse(new ReverseTransactionCommand(transactionId));

      @SuppressWarnings("unchecked")
      ArgumentCaptor<Collection<UUID>> locked = ArgumentCaptor.forClass(Collection.class);
      then(walletRepository).should().lockAllForUpdate(locked.capture());
      assertThat(locked.getValue()).containsExactlyInAnyOrder(senderId, receiverId, feeWalletId);
    }

    @Test
    @DisplayName("Should refuse to reverse when the receiver no longer holds the principal")
    void reverse_WhenReceiverHasSpentFunds_ShouldThrowInsufficientFunds() {
      stubOriginal(completedTransfer("100.00", "5.00"));
      given(ledgerRepository.computeBalanceByWalletId(receiverId))
          .willReturn(new BigDecimal("40.00"));
      given(ledgerRepository.computeBalanceByWalletId(senderId))
          .willReturn(new BigDecimal("50.00"));

      assertThatThrownBy(() -> service.reverse(new ReverseTransactionCommand(transactionId)))
          .isInstanceOf(InsufficientFundsException.class);

      verifyNoInteractions(writeLedgerEntriesUseCase);
      then(transactionRepository).should(never()).save(any());
    }
  }
}
