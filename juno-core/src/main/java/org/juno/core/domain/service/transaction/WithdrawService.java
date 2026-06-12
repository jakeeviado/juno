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

import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.exception.transaction.IdempotencyConflictException;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Domain service contract for withdrawing funds from a wallet.
 * <p>
 * A withdrawal represents an outbound money movement from a platform wallet
 * to an external destination such as a bank account or payout channel.
 * The transaction is recorded as {@code PENDING} and transitions to
 * {@code COMPLETED} or {@code FAILED} once the payout provider confirms
 * the outcome.
 * </p>
 * <p>
 * Every withdrawal request must carry a client-generated idempotency key to
 * prevent duplicate payouts on retries. If the same key is submitted more
 * than once, a {@link IdempotencyConflictException} is thrown and no
 * new transaction is created.
 * </p>
 * */
public interface WithdrawService {

	/**
	 * Initiates a withdrawal of the specified amount from the given wallet.
	 * <p>
	 * The returned transaction will have a status of {@code PENDING}.
	 * Sufficient balance validation and ledger debiting occur downstream
	 * once the withdrawal is confirmed by the payout provider.
	 * </p>
	 *
	 * @param walletId        the UUID of the source wallet; must not be {@code null}
	 * @param amount          the amount to withdraw; must be positive
	 * @param currency        the ISO 4217 currency code (e.g. {@code "PHP"}, {@code "USD"})
	 * @param idempotencyKey  a client-generated unique key to ensure exactly-once processing;
	 *                        must not be blank
	 *
	 * @return the newly created {@link Transaction} in {@code PENDING} status
	 * @throws IdempotencyConflictException if a transaction with the given idempotency key already exists
	 * */
	Transaction withdraw(UUID walletId, BigDecimal amount, String currency, String idempotencyKey);
}
