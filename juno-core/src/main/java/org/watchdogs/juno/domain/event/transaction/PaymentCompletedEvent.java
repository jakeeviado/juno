package org.watchdogs.juno.domain.event.transaction;

import org.watchdogs.juno.domain.entity.transaction.Transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Kafka message published after a transfer has been successfully completed.
 */
public record PaymentCompletedEvent(
	   UUID       transactionId,
	   UUID       sourceWalletId,
	   UUID       targetWalletId,
	   BigDecimal amount,
	   String     currency,
	   Instant    occurredAt
) {
	public static PaymentCompletedEvent of(Transaction transaction) {
		return new PaymentCompletedEvent(
			   transaction.getId(),
			   transaction.getWalletId(),
			   transaction.getTargetWalletId(),
			   transaction.getAmount(),
			   transaction.getCurrency(),
			   Instant.now()
		);
	}
}