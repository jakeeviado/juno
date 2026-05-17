package org.watchdogs.juno.domain.exception.transaction;

import lombok.Getter;
import org.watchdogs.juno.domain.entity.transaction.Transaction;

@Getter
public class DuplicateIdempotencyKeyException extends RuntimeException {

	private final Transaction originalTransaction;

	public DuplicateIdempotencyKeyException(Transaction originalTransaction) {
		super("Transaction with this idempotency key already exists.");
		this.originalTransaction = originalTransaction;
	}
}
