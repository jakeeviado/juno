package org.watchdogs.juno.domain.port.transaction;

import org.watchdogs.juno.domain.entity.transaction.Transaction;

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
}
