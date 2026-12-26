/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.transaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.transaction.WithdrawCommand;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.application.result.transaction.WithdrawalReservation;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.exception.transaction.InsufficientFundsException;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.domain.port.repository.wallet.WalletRepository;
import org.juno.core.domain.validator.transaction.TransactionValidator;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

class WithdrawalHoldServiceTest {

  private final UUID holdWalletId = UUID.randomUUID();
  private final UUID walletId = UUID.randomUUID();
  private final UUID floatWalletId = UUID.randomUUID();
  private final UUID feeWalletId = UUID.randomUUID();
  private final UUID withdrawalId = UUID.randomUUID();

  private TransactionRepository transactionRepository;
  private LedgerRepository ledgerRepository;
  private WalletRepository walletRepository;
  private WriteLedgerEntriesUseCase writeLedger;
  private TransactionValidator validator;
  private WithdrawalHoldService service;

  @BeforeEach
  void setUp() {
    transactionRepository = mock(TransactionRepository.class);
    ledgerRepository = mock(LedgerRepository.class);
    walletRepository = mock(WalletRepository.class);
    writeLedger = mock(WriteLedgerEntriesUseCase.class);
    validator = mock(TransactionValidator.class);
    service =
        new WithdrawalHoldService(
            transactionRepository,
            ledgerRepository,
            walletRepository,
            writeLedger,
            validator,
            holdWalletId);

    when(transactionRepository.save(any()))
        .thenAnswer(
            inv -> {
              Transaction t = inv.getArgument(0);
              if (t.getId() == null) {
                t.setId(withdrawalId);
              }
              return t;
            });
    when(validator.findIdempotentReplay(any(), any())).thenReturn(Optional.empty());
    when(ledgerRepository.computeBalanceByWalletId(walletId)).thenReturn(new BigDecimal("1000.00"));
    when(ledgerRepository.computeBalanceByWalletId(holdWalletId))
        .thenReturn(new BigDecimal("500.00"));
    when(ledgerRepository.computeBalanceByWalletId(floatWalletId))
        .thenReturn(new BigDecimal("-9000.00"));
    when(ledgerRepository.computeBalanceByWalletId(feeWalletId))
        .thenReturn(new BigDecimal("40.00"));
  }

  // ---- reserve -------------------------------------------------------------------------------

  @Test
  @DisplayName("reserve records a PENDING withdrawal and holds amount + fee in the hold wallet")
  void reserveHoldsAmountPlusFee() {
    WithdrawalReservation reservation =
        service.reserve(
            command("200.00"), PaymentGatewayProvider.PAYMONGO, new BigDecimal("15.00"));

    assertThat(reservation.replayed()).isFalse();

    ArgumentCaptor<Transaction> saved = ArgumentCaptor.forClass(Transaction.class);
    verify(transactionRepository).save(saved.capture());
    Transaction tx = saved.getValue();
    assertThat(tx.getType()).isEqualTo(TransactionType.WITHDRAWAL);
    assertThat(tx.getStatus()).isEqualTo(TransactionStatus.PENDING);
    assertThat(tx.getAmount()).isEqualByComparingTo("200.00");
    assertThat(tx.getFeeAmount()).isEqualByComparingTo("15.00");
    assertThat(tx.getGatewayProvider()).isEqualTo("paymongo");
    assertThat(tx.getGatewayReference()).isNull();

    WriteLedgerEntriesCommand entry = singleLedgerWrite();
    assertThat(entry.transactionId()).isEqualTo(withdrawalId);
    assertThat(entry.sourceWalletId()).isEqualTo(walletId);
    assertThat(entry.destWalletId()).isEqualTo(holdWalletId);
    assertThat(entry.amount()).isEqualByComparingTo("215.00");
    assertThat(entry.sourceBalance()).isEqualByComparingTo("1000.00");
    assertThat(entry.destBalance()).isEqualByComparingTo("500.00");
  }

  @Test
  @DisplayName("reserve takes the locks before it reads any balance")
  void reserveLocksBeforeReadingBalances() {
    service.reserve(command("200.00"), PaymentGatewayProvider.PAYMONGO, new BigDecimal("15.00"));

    InOrder order = inOrder(walletRepository, ledgerRepository);
    order.verify(walletRepository).lockAllForUpdate(any());
    order.verify(ledgerRepository).computeBalanceByWalletId(walletId);

    @SuppressWarnings("unchecked")
    ArgumentCaptor<Collection<UUID>> locked = ArgumentCaptor.forClass(Collection.class);
    verify(walletRepository).lockAllForUpdate(locked.capture());
    assertThat(locked.getValue()).containsExactlyInAnyOrder(walletId, holdWalletId);
  }

  @Test
  @DisplayName("reserve checks funds against amount + fee, so a pending withdrawal blocks the next")
  void reserveChecksFundsIncludingFee() {
    service.reserve(command("200.00"), PaymentGatewayProvider.PAYMONGO, new BigDecimal("15.00"));

    verify(validator).validateSufficientFunds(new BigDecimal("1000.00"), new BigDecimal("215.00"));
  }

  @Test
  @DisplayName("reserve writes nothing when the funds are not there")
  void reserveWithInsufficientFundsWritesNothing() {
    doThrow(new InsufficientFundsException()).when(validator).validateSufficientFunds(any(), any());

    assertThatThrownBy(
            () ->
                service.reserve(
                    command("200.00"), PaymentGatewayProvider.PAYMONGO, new BigDecimal("15.00")))
        .isInstanceOf(InsufficientFundsException.class);

    verify(transactionRepository, never()).save(any());
    verify(writeLedger, never()).execute(any());
  }

  @Test
  @DisplayName("reserve returns the original on a replay without taking any lock")
  void reserveReplayBeforeLocks() {
    Transaction original = withdrawal(TransactionStatus.PENDING, "15.00");
    when(validator.findIdempotentReplay(any(), any())).thenReturn(Optional.of(original));

    WithdrawalReservation reservation =
        service.reserve(
            command("200.00"), PaymentGatewayProvider.PAYMONGO, new BigDecimal("15.00"));

    assertThat(reservation.replayed()).isTrue();
    assertThat(reservation.transaction()).isSameAs(original);
    verify(walletRepository, never()).lockAllForUpdate(any());
    verify(writeLedger, never()).execute(any());
  }

  @Test
  @DisplayName("reserve notices a replay that committed while it waited for the locks")
  void reserveReplayFoundAfterLocks() {
    Transaction winner = withdrawal(TransactionStatus.PENDING, "15.00");
    when(validator.findIdempotentReplay(any(), any()))
        .thenReturn(Optional.empty(), Optional.of(winner));

    WithdrawalReservation reservation =
        service.reserve(
            command("200.00"), PaymentGatewayProvider.PAYMONGO, new BigDecimal("15.00"));

    assertThat(reservation.replayed()).isTrue();
    assertThat(reservation.transaction()).isSameAs(winner);
    verify(walletRepository).lockAllForUpdate(any());
    verify(transactionRepository, never()).save(any());
    verify(writeLedger, never()).execute(any());
  }

  // ---- attachGatewayReference ----------------------------------------------------------------

  @Test
  @DisplayName("attachGatewayReference stores the reference on the locked withdrawal")
  void attachStoresTheReference() {
    Transaction tx = withdrawal(TransactionStatus.PENDING, "15.00");
    when(transactionRepository.findByIdForUpdate(withdrawalId)).thenReturn(Optional.of(tx));

    Transaction result = service.attachGatewayReference(withdrawalId, "po_123");

    assertThat(result.getGatewayReference()).isEqualTo("po_123");
    verify(transactionRepository).save(tx);
  }

  // ---- release -------------------------------------------------------------------------------

  @Test
  @DisplayName("release gives amount + fee back to the wallet and marks the withdrawal FAILED")
  void releaseReturnsTheHeldFunds() {
    Transaction tx = withdrawal(TransactionStatus.PENDING, "15.00");
    when(transactionRepository.findByIdForUpdate(withdrawalId)).thenReturn(Optional.of(tx));

    service.release(withdrawalId);

    WriteLedgerEntriesCommand entry = singleLedgerWrite();
    assertThat(entry.sourceWalletId()).isEqualTo(holdWalletId);
    assertThat(entry.destWalletId()).isEqualTo(walletId);
    assertThat(entry.amount()).isEqualByComparingTo("215.00");
    assertThat(entry.sourceBalance()).isEqualByComparingTo("500.00");
    assertThat(entry.destBalance()).isEqualByComparingTo("1000.00");
    assertThat(tx.getStatus()).isEqualTo(TransactionStatus.FAILED);
    verify(transactionRepository).save(tx);
  }

  @Test
  @DisplayName("release is a no-op unless the withdrawal is still PENDING")
  void releaseIsIdempotent() {
    for (TransactionStatus status :
        new TransactionStatus[] {
          TransactionStatus.FAILED, TransactionStatus.COMPLETED, TransactionStatus.REVERSED
        }) {
      Transaction tx = withdrawal(status, "15.00");
      when(transactionRepository.findByIdForUpdate(withdrawalId)).thenReturn(Optional.of(tx));

      service.release(withdrawalId);

      assertThat(tx.getStatus()).isEqualTo(status);
    }
    verify(writeLedger, never()).execute(any());
    verify(walletRepository, never()).lockAllForUpdate(any());
  }

  @Test
  @DisplayName("release refuses a transaction that is not a withdrawal")
  void releaseRejectsOtherTypes() {
    Transaction deposit = withdrawal(TransactionStatus.PENDING, "0.00");
    deposit.setType(TransactionType.DEPOSIT);
    when(transactionRepository.findByIdForUpdate(withdrawalId)).thenReturn(Optional.of(deposit));

    assertThatThrownBy(() -> service.release(withdrawalId))
        .isInstanceOf(IllegalArgumentException.class);
    verify(writeLedger, never()).execute(any());
  }

  // ---- settle --------------------------------------------------------------------------------

  @Test
  @DisplayName("settle pays the principal to the float wallet and the fee to the fee wallet")
  void settlePaysOutPrincipalAndFee() {
    Transaction tx = withdrawal(TransactionStatus.PENDING, "15.00");
    when(transactionRepository.findByIdForUpdate(withdrawalId)).thenReturn(Optional.of(tx));

    service.settle(withdrawalId, floatWalletId, feeWalletId);

    ArgumentCaptor<WriteLedgerEntriesCommand> writes =
        ArgumentCaptor.forClass(WriteLedgerEntriesCommand.class);
    verify(writeLedger, times(2)).execute(writes.capture());

    WriteLedgerEntriesCommand principal = writes.getAllValues().get(0);
    assertThat(principal.sourceWalletId()).isEqualTo(holdWalletId);
    assertThat(principal.destWalletId()).isEqualTo(floatWalletId);
    assertThat(principal.amount()).isEqualByComparingTo("200.00");
    assertThat(principal.sourceBalance()).isEqualByComparingTo("500.00");

    WriteLedgerEntriesCommand fee = writes.getAllValues().get(1);
    assertThat(fee.sourceWalletId()).isEqualTo(holdWalletId);
    assertThat(fee.destWalletId()).isEqualTo(feeWalletId);
    assertThat(fee.amount()).isEqualByComparingTo("15.00");
    // the hold wallet already paid 200 above: 500 - 200, not the stale 500
    assertThat(fee.sourceBalance()).isEqualByComparingTo("300.00");

    assertThat(tx.getStatus()).isEqualTo(TransactionStatus.COMPLETED);
  }

  @Test
  @DisplayName("settle writes a single entry and skips the fee wallet when there is no fee")
  void settleWithoutFee() {
    Transaction tx = withdrawal(TransactionStatus.PENDING, "0.00");
    when(transactionRepository.findByIdForUpdate(withdrawalId)).thenReturn(Optional.of(tx));

    service.settle(withdrawalId, floatWalletId, null);

    verify(writeLedger, times(1)).execute(any());
    @SuppressWarnings("unchecked")
    ArgumentCaptor<Collection<UUID>> locked = ArgumentCaptor.forClass(Collection.class);
    verify(walletRepository).lockAllForUpdate(locked.capture());
    assertThat(locked.getValue()).containsExactlyInAnyOrder(holdWalletId, floatWalletId, null);
    assertThat(tx.getStatus()).isEqualTo(TransactionStatus.COMPLETED);
  }

  @Test
  @DisplayName("settle refuses to drop a fee silently when no fee wallet is configured")
  void settleWithFeeButNoFeeWalletFails() {
    Transaction tx = withdrawal(TransactionStatus.PENDING, "15.00");
    when(transactionRepository.findByIdForUpdate(withdrawalId)).thenReturn(Optional.of(tx));

    assertThatThrownBy(() -> service.settle(withdrawalId, floatWalletId, null))
        .isInstanceOf(IllegalStateException.class);

    verify(writeLedger, never()).execute(any());
    assertThat(tx.getStatus()).isEqualTo(TransactionStatus.PENDING);
  }

  @Test
  @DisplayName(
      "settle is a no-op for a duplicate notification, so the payout is never booked twice")
  void settleIsIdempotent() {
    Transaction tx = withdrawal(TransactionStatus.COMPLETED, "15.00");
    when(transactionRepository.findByIdForUpdate(withdrawalId)).thenReturn(Optional.of(tx));

    service.settle(withdrawalId, floatWalletId, feeWalletId);

    verify(writeLedger, never()).execute(any());
    verify(walletRepository, never()).lockAllForUpdate(any());
  }

  // ---- helpers -------------------------------------------------------------------------------

  private WriteLedgerEntriesCommand singleLedgerWrite() {
    ArgumentCaptor<WriteLedgerEntriesCommand> captor =
        ArgumentCaptor.forClass(WriteLedgerEntriesCommand.class);
    verify(writeLedger, times(1)).execute(captor.capture());
    return captor.getValue();
  }

  private WithdrawCommand command(String amount) {
    return new WithdrawCommand(walletId, new BigDecimal(amount), "PHP", "key-1", "card");
  }

  private Transaction withdrawal(TransactionStatus status, String fee) {
    return Transaction.builder()
        .id(withdrawalId)
        .idempotencyKey("key-1")
        .walletId(walletId)
        .type(TransactionType.WITHDRAWAL)
        .status(status)
        .amount(new BigDecimal("200.00"))
        .feeAmount(new BigDecimal(fee))
        .currency("PHP")
        .gatewayProvider("paymongo")
        .build();
  }
}
