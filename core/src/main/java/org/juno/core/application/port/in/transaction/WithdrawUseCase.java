/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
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
   * @throws IdempotencyConflictException If a transaction with the given idempotency key exists.
   */
  Transaction withdraw(WithdrawCommand withdrawCommand);
}
