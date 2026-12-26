/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.port.repository.transaction;

import java.util.Optional;
import java.util.UUID;
import org.juno.core.domain.common.PagedResult;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.model.TransactionFilter;

/** Outbound domain repository port for {@link Transaction} persistence. */
public interface TransactionRepository {

  /** Persists a new transaction or updates an existing one. */
  Transaction save(Transaction transaction);

  /** Retrieves a transaction by its unique identifier. */
  Optional<Transaction> findById(UUID id);

  /** Like {@link #findById} but takes a pessimistic write lock on the row. */
  Optional<Transaction> findByIdForUpdate(UUID id);

  /** Retrieves a transaction by its idempotency key. */
  Optional<Transaction> findByIdempotencyKey(String idempotencyKey);

  /** Finds a transaction by its external gateway reference. */
  Optional<Transaction> findByGatewayReference(String gatewayRef);

  /** Like {@link #findByGatewayReference} but takes a pessimistic write lock on the row. */
  Optional<Transaction> findByGatewayReferenceForUpdate(String gatewayRef);

  /** Retrieves a paginated list of transactions filtered by the specified criteria. */
  PagedResult<Transaction> findAll(TransactionFilter query);
}
