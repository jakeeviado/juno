/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.application.port.in.transaction;

import org.juno.core.application.command.transaction.WithdrawCommand;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.exception.transaction.IdempotencyConflictException;

/**
 * Input port interface for withdrawing funds from a wallet.
 *
 * <p>An outbound money movement to an external payout destination. Withdrawals start as {@code
 * PENDING} until confirmed by the payout provider.
 *
 * <p>Requires an idempotency key to prevent duplicate payouts on retries.
 */
public interface WithdrawUseCase {

  /**
   * Initiates a withdrawal transaction.
   *
   * @param withdrawCommand withdrawal command payload.
   * @return the newly created {@link Transaction} in {@code PENDING} status.
   * @throws IdempotencyConflictException If the idempotency key was already used for a different
   *     request. A retry of the same request returns the original transaction instead.
   */
  Transaction withdraw(WithdrawCommand withdrawCommand);
}
