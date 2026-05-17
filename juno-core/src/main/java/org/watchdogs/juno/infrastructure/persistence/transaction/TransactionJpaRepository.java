package org.watchdogs.juno.infrastructure.persistence.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.watchdogs.juno.domain.entity.transaction.Transaction;

import java.util.Optional;
import java.util.UUID;

public interface TransactionJpaRepository extends JpaRepository<Transaction, UUID> {
	Optional<Transaction> findByIdempotencyKey(String idempotencyKey);
}
