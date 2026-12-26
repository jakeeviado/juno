/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.juno.core.application.command.transaction.TransferCommand;
import org.juno.core.application.port.in.transaction.TransferUseCase;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.exception.transaction.InsufficientFundsException;
import org.springframework.beans.factory.annotation.Autowired;

/** A transfer that charges a fee, run end to end against a real database. */
class TransferLedgerIntegrationTest extends PostgresIntegrationTest {

  @Autowired TransferUseCase transferUseCase;

  @Test
  void transferWithFeeMovesTheRightAmountsAndTheLedgerSumsToZero() {
    UUID sender = createWallet();
    UUID receiver = createWallet();
    fund(sender, "100.00");
    BigDecimal feeWalletBefore = balanceOf(FEE_WALLET_ID);

    Transaction transaction =
        transferUseCase.transfer(
            new TransferCommand(sender, receiver, new BigDecimal("40.00"), "PHP", newKey()));

    assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.COMPLETED);
    assertThat(transaction.getFeeAmount()).isEqualByComparingTo(TRANSFER_FEE);

    // the sender pays the amount plus the fee, the receiver gets the amount, the platform the fee
    assertThat(balanceOf(sender)).isEqualByComparingTo("55.00");
    assertThat(balanceOf(receiver)).isEqualByComparingTo("40.00");
    assertThat(balanceOf(FEE_WALLET_ID).subtract(feeWalletBefore))
        .isEqualByComparingTo(TRANSFER_FEE);

    // two double-entry pairs (amount and fee), each leg with a counterpart
    assertThat(ledgerEntryCount(transaction.getId())).isEqualTo(4);
    assertThat(netLedgerOf(transaction.getId())).isEqualByComparingTo("0");

    // the balance_after the ledger keeps on each entry agrees with the sum of the entries
    assertThat(ledgerRepository.computeBalanceByWalletId(sender))
        .isEqualByComparingTo(balanceOf(sender));
    assertThat(ledgerRepository.computeBalanceByWalletId(receiver))
        .isEqualByComparingTo(balanceOf(receiver));
    assertThat(ledgerRepository.computeBalanceByWalletId(FEE_WALLET_ID))
        .isEqualByComparingTo(balanceOf(FEE_WALLET_ID));

    // what was stored is what was returned
    assertThat(
            jdbc.queryForObject(
                "SELECT status FROM transactions WHERE id = ?", String.class, transaction.getId()))
        .isEqualTo("COMPLETED");
    assertThat(
            jdbc.queryForObject(
                "SELECT fee_amount FROM transactions WHERE id = ?",
                BigDecimal.class,
                transaction.getId()))
        .isEqualByComparingTo(TRANSFER_FEE);
  }

  @Test
  void transferThatCannotCoverTheAmountPlusFeeMovesNothing() {
    UUID sender = createWallet();
    UUID receiver = createWallet();
    fund(sender, "40.00"); // covers the amount, not the amount plus the 5.00 fee

    assertThatThrownBy(
            () ->
                transferUseCase.transfer(
                    new TransferCommand(
                        sender, receiver, new BigDecimal("40.00"), "PHP", newKey())))
        .isInstanceOf(InsufficientFundsException.class);

    assertThat(balanceOf(sender)).isEqualByComparingTo("40.00");
    assertThat(balanceOf(receiver)).isEqualByComparingTo("0");
    assertThat(
            jdbc.queryForObject(
                "SELECT COUNT(*) FROM transactions WHERE source_wallet_id = ?", Long.class, sender))
        .as("transactions recorded for the sender (the funding deposit)")
        .isEqualTo(1L);
  }
}
