package org.juno.core.domain.service.ledger;

import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;

/**
 * Service contract for writing a double-entry ledger pair for a completed transaction.
 */
public interface WriteLedgerEntriesService {

	/**
	 * Writes a DEBIT entry on the source wallet and a CREDIT entry on the destination
	 * wallet for the given transaction. Both entries are written atomically — if either
	 * fails, the entire operation rolls back.
	 */
	void execute(WriteLedgerEntriesCommand command);
}
