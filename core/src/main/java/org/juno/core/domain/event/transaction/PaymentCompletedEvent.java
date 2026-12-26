/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.event.transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.juno.core.domain.entity.transaction.Transaction;

/** Kafka message published after a transfer has been successfully completed. */
public record PaymentCompletedEvent(
    UUID transactionId,
    UUID sourceWalletId,
    UUID targetWalletId,
    BigDecimal amount,
    String currency,
    Instant occurredAt) {
  public static PaymentCompletedEvent of(Transaction transaction) {
    return new PaymentCompletedEvent(
        transaction.getId(),
        transaction.getWalletId(),
        transaction.getTargetWalletId(),
        transaction.getAmount(),
        transaction.getCurrency(),
        Instant.now());
  }
}
