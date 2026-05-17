package org.watchdogs.juno.domain.validator.transaction;

import org.springframework.stereotype.Component;
import org.watchdogs.juno.domain.exception.transaction.DuplicateIdempotencyKeyException;
import org.watchdogs.juno.domain.port.transaction.TransactionRepository;
import org.watchdogs.juno.domain.port.wallet.WalletRepository;

/**
 * Domain validator for {@link org.watchdogs.juno.domain.entity.transaction.Transaction} business rules.
 * <p>
 * Encapsulates invariants that must hold before a transaction operation is allowed
 * to proceed. Depends on {@link WalletRepository} to query wallet state.
 * </p>
 */
@Component
public class TransactionValidator {

	private final TransactionRepository transactionRepository;

	public TransactionValidator(TransactionRepository transactionRepository) {
		this.transactionRepository = transactionRepository;
	}

	/**
	 * Validates that no transaction has already been recorded for the given idempotency key.
	 * */
	public void validateIdempotencyKey(String idempotencyKey) {
		transactionRepository.findByIdempotencyKey(idempotencyKey).ifPresent(existing -> {
			throw new DuplicateIdempotencyKeyException(existing);
		});
	}
}
