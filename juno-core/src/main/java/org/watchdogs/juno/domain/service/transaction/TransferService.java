package org.watchdogs.juno.domain.service.transaction;

import org.watchdogs.juno.application.command.transaction.TransferCommand;
import org.watchdogs.juno.domain.entity.transaction.Transaction;
import org.watchdogs.juno.domain.exception.transaction.DuplicateIdempotencyKeyException;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Domain service contract for transferring funds between wallets.
 * <p>
 * A transfer represents an internal money movement between two wallets
 * held within the platform. Unlike deposits and withdrawals, no external
 * gateway is involved — funds are debited from the source wallet and
 * credited to the destination wallet atomically via double-entry ledger
 * entries.
 * </p>
 * <p>
 * Every transfer request must carry a client-generated idempotency key to
 * prevent duplicate transfers on retries. If the same key is submitted
 * more than once, a {@link DuplicateIdempotencyKeyException} is thrown
 * and no new transaction is created.
 * </p>
 * */
public interface TransferService {

	/**
	 * Initiates a transfer of the specified amount from one wallet to another.
	 * <p>
	 * Both wallets must exist and hold the same currency. The source wallet
	 * must have sufficient balance to cover the transfer amount. The returned
	 * transaction will have a status of {@code PENDING} until the corresponding
	 * ledger entries are written and both balances are updated.
	 * </p>
	 *
	 * @return the newly created {@link Transaction} in {@code PENDING} status
	 * @throws DuplicateIdempotencyKeyException if a transaction with the given idempotency key already exists
	 * */
	Transaction transfer(TransferCommand transferCommand);
}
