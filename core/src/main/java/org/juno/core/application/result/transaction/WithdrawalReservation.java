/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.result.transaction;

import org.juno.core.domain.entity.transaction.Transaction;

/**
 * Outcome of reserving funds for a withdrawal.
 *
 * @param transaction the PENDING withdrawal: newly created, or the original one on a replay
 * @param replayed {@code true} when the idempotency key had already been used by the same request,
 *     in which case nothing was reserved this time and the gateway must not be called again
 */
public record WithdrawalReservation(Transaction transaction, boolean replayed) {

  public static WithdrawalReservation created(Transaction transaction) {
    return new WithdrawalReservation(transaction, false);
  }

  public static WithdrawalReservation replayOf(Transaction transaction) {
    return new WithdrawalReservation(transaction, true);
  }
}
