package org.watchdogs.juno.domain.service.transaction;

import org.watchdogs.juno.domain.entity.transaction.Transaction;
import org.watchdogs.juno.domain.exception.transaction.DuplicateIdempotencyKeyException;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Domain service contract for withdrawing funds from a wallet.
 * <p>
 * A withdrawal represents an outbound money movement from a platform wallet
 * to an external destination such as a bank account or payout channel.
 * The transaction is recorded as {@code PENDING} and transitions to
 * {@code COMPLETED} or {@code FAILED} once the payout provider confirms
 * the outcome.
 * </p>
 * <p>
 * Every withdrawal request must carry a client-generated idempotency key to
 * prevent duplicate payouts on retries. If the same key is submitted more
 * than once, a {@link DuplicateIdempotencyKeyException} is thrown and no
 * new transaction is created.
 * </p>
 * */
public interface WithdrawService {

	/**
	 * Initiates a withdrawal of the specified amount from the given wallet.
	 * <p>
	 * The returned transaction will have a status of {@code PENDING}.
	 * Sufficient balance validation and ledger debiting occur downstream
	 * once the withdrawal is confirmed by the payout provider.
	 * </p>
	 *
	 * @param walletId        the UUID of the source wallet; must not be {@code null}
	 * @param amount          the amount to withdraw; must be positive
	 * @param currency        the ISO 4217 currency code (e.g. {@code "PHP"}, {@code "USD"})
	 * @param idempotencyKey  a client-generated unique key to ensure exactly-once processing;
	 *                        must not be blank
	 *
	 * @return the newly created {@link Transaction} in {@code PENDING} status
	 * @throws DuplicateIdempotencyKeyException if a transaction with the given idempotency key already exists
	 * */
	Transaction withdraw(UUID walletId, BigDecimal amount, String currency, String idempotencyKey);
}
