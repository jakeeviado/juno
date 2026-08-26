/*
 * Juno Core - Payment & Wallet Engine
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
package org.juno.core.domain.port.repository.transaction;

import org.juno.core.domain.common.PagedResult;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.infrastructure.web.dto.transaction.request.TransactionFilterQuery;

import java.util.Optional;
import java.util.UUID;

/**
 * Port interface defining persistence operations for {@link Transaction} entities.
 *
 * <p>This interface follows the hexagonal architecture pattern, decoupling the
 * domain from any specific persistence implementation.
 * Adapters in the infrastructure layer are expected to implement this contract.
 * <p>
 * <p>Idempotency key lookups ({@link #findByIdempotencyKey}) are provided to
 * support safe retry semantics, so callers can detect duplicate submissions before
 * persisting a new transaction.
 * </p>
 * */
public interface TransactionRepository {

	/**
	 * Persists a new transaction or updates an existing one.
	 * */
	Transaction save(Transaction transaction);

	/**
	 * Retrieves a transaction by its unique identifier.
	 * */
	Optional<Transaction> findById(UUID id);

	/**
	 * Retrieves a transaction by its idempotency key.
	 * */
	Optional<Transaction> findByIdempotencyKey(String idempotencyKey);

    Optional<Transaction> findByGatewayReference(String gatewayRef);

	/**
	 * Retrieves a paginated list of transactions filtered by the specified criteria.
	 */
	PagedResult<Transaction> findAll(TransactionFilterQuery query);
}
