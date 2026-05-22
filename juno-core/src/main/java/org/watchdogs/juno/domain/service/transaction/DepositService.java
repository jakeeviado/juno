package org.watchdogs.juno.domain.service.transaction;

import org.watchdogs.juno.application.command.transaction.DepositCommand;
import org.watchdogs.juno.domain.entity.transaction.Transaction;
import org.watchdogs.juno.domain.exception.transaction.DuplicateIdempotencyKeyException;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Domain service contract for depositing funds into a wallet.
 * <p>
 * A deposit represents an inbound money movement from an external source
 * (e.g. a payment gateway such as PayMongo or Stripe) into a wallet held
 * within the platform. The transaction is recorded as {@code PENDING} until
 * the gateway confirms the payment via webhook.
 * </p>
 * <p>
 * Every deposit request must carry a client-generated idempotency key to
 * prevent duplicate processing on retries. If the same key is submitted
 * more than once, a {@link DuplicateIdempotencyKeyException} is thrown
 * and no new transaction is created.
 * </p>
 * */
public interface DepositService {

	/**
	 * Initiates a deposit of the specified amount into the given wallet.
	 * <p>
	 * The returned transaction will have a status of {@code PENDING}.
	 * It transitions to {@code COMPLETED} or {@code FAILED} only after
	 * the payment gateway confirms the outcome via webhook.
	 * </p>
	 *
	 * @return the newly created {@link Transaction} in {@code PENDING} status
	 * @throws DuplicateIdempotencyKeyException if a transaction with the given idempotency key already exists
	 * */
	Transaction deposit(DepositCommand depositCommand);
}
