/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.port.in.transaction;

import org.juno.core.application.command.transaction.TransferCommand;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.exception.transaction.IdempotencyConflictException;

/**
 * Input port interface for transferring funds between wallets.
 *
 * <p>An internal money movement between two platform wallets. Requires both wallets to share the
 * same currency and the source to have sufficient balance. Executed atomically via double-entry
 * ledger entries.
 *
 * <p>Every request requires an idempotency key to prevent duplicate processing on retries.
 */
public interface TransferUseCase {

  /**
   * Initiates a fund transfer between wallets.
   *
   * @param transferCommand transfer command payload.
   * @return the newly created {@link Transaction} in {@code PENDING} status.
   * @throws IdempotencyConflictException If the idempotency key was already used for a different
   *     request. A retry of the same request returns the original transaction instead.
   */
  Transaction transfer(TransferCommand transferCommand);
}
