/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.juno.core.application.command.transaction.TransferCommand;
import org.juno.core.application.port.in.transaction.TransferUseCase;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.event.transaction.PaymentCompletedEvent;
import org.juno.core.domain.exception.transaction.IdempotencyConflictException;
import org.springframework.beans.factory.annotation.Autowired;

/** Retrying a request with the same idempotency key must never move money twice. */
class IdempotencyIntegrationTest extends PostgresIntegrationTest {

  @Autowired TransferUseCase transferUseCase;

  @Test
  void replayingAKeyReturnsTheOriginalTransactionAndMovesMoneyOnce() {
    UUID sender = createWallet();
    UUID receiver = createWallet();
    fund(sender, "100.00");
    TransferCommand command =
        new TransferCommand(sender, receiver, new BigDecimal("40.00"), "PHP", newKey());

    Transaction first = transferUseCase.transfer(command);
    Transaction second = transferUseCase.transfer(command);
    Transaction third = transferUseCase.transfer(command);

    assertThat(second.getId()).isEqualTo(first.getId());
    assertThat(third.getId()).isEqualTo(first.getId());
    assertThat(transactionsWithKey(command.idempotencyKey())).isEqualTo(1);
    assertThat(ledgerEntryCount(first.getId())).isEqualTo(4);
    assertThat(balanceOf(sender)).isEqualByComparingTo("55.00");
    assertThat(balanceOf(receiver)).isEqualByComparingTo("40.00");
    verify(paymentEventPublisher, times(1))
        .publishPaymentCompleted(any(PaymentCompletedEvent.class));
  }

  @Test
  void simultaneousRetriesOfOneRequestCreateOneTransaction() throws Exception {
    UUID sender = createWallet();
    UUID receiver = createWallet();
    fund(sender, "100.00");
    TransferCommand command =
        new TransferCommand(sender, receiver, new BigDecimal("40.00"), "PHP", newKey());

    List<Outcome<UUID>> outcomes =
        runConcurrently(10, () -> transferUseCase.transfer(command).getId());

    assertThat(outcomes)
        .as("a retry is not an error, it gets the original result back")
        .allSatisfy(o -> assertThat(o.error()).isNull());
    Set<UUID> ids = outcomes.stream().map(Outcome::value).collect(Collectors.toSet());
    assertThat(ids).hasSize(1);
    assertThat(transactionsWithKey(command.idempotencyKey())).isEqualTo(1);
    assertThat(ledgerEntryCount(ids.iterator().next())).isEqualTo(4);
    assertThat(balanceOf(sender)).isEqualByComparingTo("55.00");
    assertThat(balanceOf(receiver)).isEqualByComparingTo("40.00");
    verify(paymentEventPublisher, times(1))
        .publishPaymentCompleted(any(PaymentCompletedEvent.class));
  }

  @Test
  void reusingAKeyForADifferentRequestIsRejectedAndMovesNothing() {
    UUID sender = createWallet();
    UUID receiver = createWallet();
    fund(sender, "100.00");
    String key = newKey();
    transferUseCase.transfer(
        new TransferCommand(sender, receiver, new BigDecimal("40.00"), "PHP", key));

    assertThatThrownBy(
            () ->
                transferUseCase.transfer(
                    new TransferCommand(sender, receiver, new BigDecimal("41.00"), "PHP", key)))
        .isInstanceOf(IdempotencyConflictException.class);

    assertThat(transactionsWithKey(key)).isEqualTo(1);
    assertThat(balanceOf(sender)).isEqualByComparingTo("55.00");
    assertThat(balanceOf(receiver)).isEqualByComparingTo("40.00");
  }

  private long transactionsWithKey(String key) {
    return jdbc.queryForObject(
        "SELECT COUNT(*) FROM transactions WHERE idempotency_key = ?", Long.class, key);
  }
}
