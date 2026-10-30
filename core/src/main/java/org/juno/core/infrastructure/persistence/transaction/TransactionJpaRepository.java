/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.infrastructure.persistence.transaction;

import java.util.Optional;
import java.util.UUID;
import org.juno.core.domain.entity.transaction.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Spring Data JPA repository and specification executor for persistent {@link Transaction} storage.
 */
public interface TransactionJpaRepository
    extends JpaRepository<Transaction, UUID>, JpaSpecificationExecutor<Transaction> {

  /** Finds a transaction by its idempotency key. */
  Optional<Transaction> findByIdempotencyKey(String idempotencyKey);

  /** Finds a transaction by its external gateway reference. */
  Optional<Transaction> findByGatewayReference(String gatewayRef);
}
