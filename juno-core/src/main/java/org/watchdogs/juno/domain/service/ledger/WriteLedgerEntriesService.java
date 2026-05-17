package org.watchdogs.juno.domain.service.ledger;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Service contract for writing a double-entry ledger pair for a completed transaction.
 */
public interface WriteLedgerEntriesService {

	/**
	 * Writes a DEBIT entry on the source wallet and a CREDIT entry on the destination
	 * wallet for the given transaction. Both entries are written atomically — if either
	 * fails, the entire operation rolls back.
	 */
	void execute(UUID transactionId,
	             UUID sourceWalletId,
	             UUID destWalletId,
	             BigDecimal amount,
	             String currency,
	             BigDecimal sourceBalance,
	             BigDecimal destBalance);
}
