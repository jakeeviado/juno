/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.persistence.transaction;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.juno.core.domain.entity.transaction.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

/**
 * Spring Data JPA repository and specification executor for persistent {@link Transaction} storage.
 */
public interface TransactionJpaRepository
    extends JpaRepository<Transaction, UUID>, JpaSpecificationExecutor<Transaction> {

  /** Finds a transaction by its idempotency key. */
  Optional<Transaction> findByIdempotencyKey(String idempotencyKey);

  /** Finds a transaction by its external gateway reference. */
  Optional<Transaction> findByGatewayReference(String gatewayRef);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT t FROM Transaction t WHERE t.id = :id")
  Optional<Transaction> findByIdForUpdate(UUID id);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT t FROM Transaction t WHERE t.gatewayReference = :gatewayRef")
  Optional<Transaction> findByGatewayReferenceForUpdate(String gatewayRef);
}
