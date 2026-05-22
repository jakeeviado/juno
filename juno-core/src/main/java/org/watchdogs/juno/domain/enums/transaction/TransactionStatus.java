package org.watchdogs.juno.domain.enums.transaction;

/**
 * Defines the lifecycle status of a {@code Transaction}
 * @see org.watchdogs.juno.domain.entity.transaction.Transaction
 * */
public enum TransactionStatus {
	INITIATED,
	PENDING,
	COMPLETED,
	FAILED
}
