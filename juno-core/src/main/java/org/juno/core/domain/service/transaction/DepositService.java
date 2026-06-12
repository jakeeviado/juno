/*
 * Juno Core - Payment & Wallet Engine
 * Copyright (C) 2026 Jake Viado (oomkilled)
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
package org.juno.core.domain.service.transaction;

import org.juno.core.application.command.transaction.DepositCommand;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.exception.transaction.IdempotencyConflictException;

/**
 * Domain service contract for depositing funds into a wallet.
 * <p>
 * A deposit represents an inbound money movement from an external source
 * (e.g. a payment gateway such as PayMongo or Stripe) into a wallet held
 * within the platform. The transaction is recorded as {@code PENDING} until
 * the gateway confirms the payment via webhook.
 * </p>
 * <p>
 * Every deposit request must carry a client-generated idempotency key to
 * prevent duplicate processing on retries. If the same key is submitted
 * more than once, a {@link IdempotencyConflictException} is thrown
 * and no new transaction is created.
 * </p>
 * */
public interface DepositService {

	/**
	 * Initiates a deposit of the specified amount into the given wallet.
	 * <p>
	 * The returned transaction will have a status of {@code PENDING}.
	 * It transitions to {@code COMPLETED} or {@code FAILED} only after
	 * the payment gateway confirms the outcome via webhook.
	 * </p>
	 *
	 * @return the newly created {@link Transaction} in {@code PENDING} status
	 * @throws IdempotencyConflictException if a transaction with the given idempotency key already exists
	 * */
	Transaction deposit(DepositCommand depositCommand);
}
