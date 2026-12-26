/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.webhook.settlement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.webhook.PaymentSuccessCommand;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.application.port.in.transaction.WithdrawalHoldUseCase;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.domain.port.repository.wallet.WalletRepository;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentSuccessServiceTest {

  private static final String GATEWAY_REF = "pi_123";

  @Mock private WriteLedgerEntriesUseCase writeLedgerEntriesUseCase;
  @Mock private TransactionRepository transactionRepository;
  @Mock private LedgerRepository ledgerRepository;
  @Mock private WalletRepository walletRepository;
  @Mock private WithdrawalHoldUseCase withdrawalHoldUseCase;

  @InjectMocks private PaymentSuccessService service;

  @Captor private ArgumentCaptor<WriteLedgerEntriesCommand> ledgerCaptor;

  private Transaction deposit(TransactionStatus status, UUID walletId, String fee) {
    return Transaction.builder()
        .id(UUID.randomUUID())
        .walletId(walletId)
        .type(TransactionType.DEPOSIT)
        .status(status)
        .amount(new BigDecimal("100.00"))
        .feeAmount(new BigDecimal(fee))
        .currency("PHP")
        .gatewayReference(GATEWAY_REF)
        .build();
  }

  @Test
  @DisplayName("Fee entry must chain the float balance from the net-amount debit")
  void feeEntryChainsFloatBalanceFromNetDebit() {
    UUID floatId = UUID.randomUUID();
    UUID feeId = UUID.randomUUID();
    UUID walletId = UUID.randomUUID();
    given(transactionRepository.findByGatewayReferenceForUpdate(GATEWAY_REF))
        .willReturn(Optional.of(deposit(TransactionStatus.PENDING, walletId, "3.00")));
    given(ledgerRepository.computeBalanceByWalletId(floatId)).willReturn(new BigDecimal("1000.00"));
    given(ledgerRepository.computeBalanceByWalletId(walletId)).willReturn(new BigDecimal("10.00"));
    given(ledgerRepository.computeBalanceByWalletId(feeId)).willReturn(new BigDecimal("2.00"));

    service.handleSuccessfulPayment(new PaymentSuccessCommand(GATEWAY_REF, floatId, feeId));

    then(writeLedgerEntriesUseCase).should(times(2)).execute(ledgerCaptor.capture());

    WriteLedgerEntriesCommand net = ledgerCaptor.getAllValues().get(0);
    assertThat(net.amount()).isEqualByComparingTo("97.00");
    assertThat(net.sourceBalance()).isEqualByComparingTo("1000.00");

    WriteLedgerEntriesCommand fee = ledgerCaptor.getAllValues().get(1);
    assertThat(fee.destWalletId()).isEqualTo(feeId);
    assertThat(fee.amount()).isEqualByComparingTo("3.00");
    // float already paid 97 above: 1000 - 97, not the stale 1000
    assertThat(fee.sourceBalance()).isEqualByComparingTo("903.00");

    // the float wallet ends at 1000 - 97 - 3 = 900, i.e. it paid the full 100 deposit
    assertThat(fee.sourceBalance().subtract(fee.amount())).isEqualByComparingTo("900.00");
  }

  @Test
  @DisplayName("Locks float and user wallets, and the fee wallet only when a fee is charged")
  void locksOnlyWalletsItWritesTo() {
    UUID floatId = UUID.randomUUID();
    UUID feeId = UUID.randomUUID();
    UUID walletId = UUID.randomUUID();
    given(transactionRepository.findByGatewayReferenceForUpdate(GATEWAY_REF))
        .willReturn(Optional.of(deposit(TransactionStatus.PENDING, walletId, "0.00")));
    given(ledgerRepository.computeBalanceByWalletId(any())).willReturn(BigDecimal.TEN);

    service.handleSuccessfulPayment(new PaymentSuccessCommand(GATEWAY_REF, floatId, feeId));

    @SuppressWarnings("unchecked")
    ArgumentCaptor<Collection<UUID>> locked = ArgumentCaptor.forClass(Collection.class);
    then(walletRepository).should().lockAllForUpdate(locked.capture());
    assertThat(locked.getValue()).containsExactlyInAnyOrder(floatId, walletId, null);
    then(writeLedgerEntriesUseCase).should(times(1)).execute(any());
  }

  @Test
  @DisplayName("A duplicate webhook for a COMPLETED transaction writes nothing")
  void alreadyCompletedIsSkipped() {
    given(transactionRepository.findByGatewayReferenceForUpdate(GATEWAY_REF))
        .willReturn(Optional.of(deposit(TransactionStatus.COMPLETED, UUID.randomUUID(), "3.00")));

    service.handleSuccessfulPayment(
        new PaymentSuccessCommand(GATEWAY_REF, UUID.randomUUID(), UUID.randomUUID()));

    then(writeLedgerEntriesUseCase).should(never()).execute(any());
    then(walletRepository).should(never()).lockAllForUpdate(any());
  }

  @Test
  @DisplayName("A successful withdrawal payout settles its hold instead of crediting the wallet")
  void withdrawalSettlesItsHold() {
    UUID floatId = UUID.randomUUID();
    UUID feeId = UUID.randomUUID();
    Transaction withdrawal =
        Transaction.builder()
            .id(UUID.randomUUID())
            .walletId(UUID.randomUUID())
            .type(TransactionType.WITHDRAWAL)
            .status(TransactionStatus.PENDING)
            .amount(new BigDecimal("100.00"))
            .feeAmount(new BigDecimal("3.00"))
            .currency("PHP")
            .gatewayReference(GATEWAY_REF)
            .build();
    given(transactionRepository.findByGatewayReferenceForUpdate(GATEWAY_REF))
        .willReturn(Optional.of(withdrawal));

    service.handleSuccessfulPayment(new PaymentSuccessCommand(GATEWAY_REF, floatId, feeId));

    then(withdrawalHoldUseCase).should().settle(withdrawal.getId(), floatId, feeId);
    // the deposit path must not run: no credit to the withdrawing wallet, no status change here
    then(writeLedgerEntriesUseCase).should(never()).execute(any());
    then(walletRepository).should(never()).lockAllForUpdate(any());
    then(transactionRepository).should(never()).save(any());
  }
}
