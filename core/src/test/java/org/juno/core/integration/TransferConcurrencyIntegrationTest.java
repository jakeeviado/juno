/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.juno.core.application.command.transaction.TransferCommand;
import org.juno.core.application.port.in.transaction.TransferUseCase;
import org.juno.core.domain.exception.transaction.InsufficientFundsException;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Proves that the wallet row locks serialize concurrent transfers. Without them, every thread would
 * read the same balance, all of them would pass the funds check, and the wallet would go negative.
 */
class TransferConcurrencyIntegrationTest extends PostgresIntegrationTest {

  private static final int THREADS = 20;

  @Autowired TransferUseCase transferUseCase;

  @Test
  void concurrentTransfersFromOneWalletNeverOverdrawIt() throws Exception {
    // Each transfer costs 10.00 + 5.00 fee = 15.00. 100.00 pays for six of them and leaves 10.00,
    // which is not enough for a seventh, so exactly six may succeed and the rest must be refused.
    UUID sender = createWallet();
    UUID receiver = createWallet();
    fund(sender, "100.00");
    BigDecimal feeWalletBefore = balanceOf(FEE_WALLET_ID);

    List<Outcome<UUID>> outcomes =
        runConcurrently(
            THREADS,
            () ->
                transferUseCase
                    .transfer(
                        new TransferCommand(
                            sender, receiver, new BigDecimal("10.00"), "PHP", newKey()))
                    .getId());

    List<Outcome<UUID>> succeeded = outcomes.stream().filter(Outcome::succeeded).toList();
    List<Outcome<UUID>> refused = outcomes.stream().filter(o -> !o.succeeded()).toList();

    assertThat(succeeded).hasSize(6);
    assertThat(refused).hasSize(THREADS - 6);
    assertThat(refused)
        .as("the only acceptable reason to fail is a lack of funds")
        .allSatisfy(o -> assertThat(o.error()).isInstanceOf(InsufficientFundsException.class));

    // nobody got money that was not there
    assertThat(balanceOf(sender)).isEqualByComparingTo("10.00");
    assertThat(balanceOf(receiver)).isEqualByComparingTo("60.00");
    assertThat(balanceOf(FEE_WALLET_ID).subtract(feeWalletBefore)).isEqualByComparingTo("30.00");
    assertThat(
            jdbc.queryForObject(
                "SELECT COUNT(*) FROM ledger_entries WHERE wallet_id = ? AND balance_after < 0",
                Long.class,
                sender))
        .as("ledger entries that took the sender below zero")
        .isZero();

    // Serialized transfers each start from the balance the previous one left. Two transfers that
    // read the same starting balance would break this chain even if the totals happened to add up.
    List<Map<String, Object>> entries =
        jdbc.queryForList(
            "SELECT balance_before, balance_after FROM ledger_entries WHERE wallet_id = ?"
                + " ORDER BY created_at, balance_after DESC",
            sender);
    assertThat(entries).hasSize(1 + 6 * 2); // the funding credit, then amount and fee per transfer
    BigDecimal previousAfter = null;
    for (Map<String, Object> entry : entries) {
      BigDecimal before = (BigDecimal) entry.get("balance_before");
      if (previousAfter != null) {
        assertThat(before).isEqualByComparingTo(previousAfter);
      }
      previousAfter = (BigDecimal) entry.get("balance_after");
    }

    // every successful transfer is balanced on its own
    for (Outcome<UUID> outcome : succeeded) {
      assertThat(netLedgerOf(outcome.value())).isEqualByComparingTo("0");
    }
  }
}
