package org.watchdogs.juno.domain.port.ledger;

import org.watchdogs.juno.domain.entity.ledger.LedgerEntry;

import java.math.BigDecimal;
import java.util.UUID;

public interface LedgerRepository {

	/**
	 * Computes the current balance for a wallet by summing all CREDIT
	 * entries and subtracting all DEBIT entries from {@code ledger_entries}.
	 *
	 * @param walletId the wallet to compute balance for
	 * @return the net balance, or {@link BigDecimal#ZERO} if no entries exist
	 */
	BigDecimal computeBalanceByWalletId(UUID walletId);

	LedgerEntry save(LedgerEntry entry);
}
