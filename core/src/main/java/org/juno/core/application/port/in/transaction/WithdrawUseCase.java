/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.port.in.transaction;

import org.juno.core.application.command.transaction.WithdrawCommand;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.exception.transaction.IdempotencyConflictException;

/**
 * Input port interface for withdrawing funds from a wallet.
 *
 * <p>An outbound money movement to an external payout destination. Withdrawals start as {@code
 * PENDING} until confirmed by the payout provider. The amount plus fee is reserved the moment the
 * withdrawal is created, so a pending withdrawal already reduces the wallet's available balance; it
 * is paid out when the provider confirms and given back if the payout fails.
 *
 * <p>Requires an idempotency key to prevent duplicate payouts on retries.
 */
public interface WithdrawUseCase {

  /**
   * Initiates a withdrawal transaction.
   *
   * @param withdrawCommand withdrawal command payload.
   * @return the newly created {@link Transaction} in {@code PENDING} status.
   * @throws org.juno.core.domain.exception.transaction.InsufficientFundsException If the available
   *     balance, after other pending withdrawals, cannot cover the amount plus fee.
   * @throws IdempotencyConflictException If the idempotency key was already used for a different
   *     request. A retry of the same request returns the original transaction instead.
   */
  Transaction withdraw(WithdrawCommand withdrawCommand);
}
