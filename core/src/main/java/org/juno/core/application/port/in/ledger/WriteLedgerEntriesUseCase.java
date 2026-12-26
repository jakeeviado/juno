/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.port.in.ledger;

import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;

/** Input port interface for writing double-entry ledger records for a transaction. */
public interface WriteLedgerEntriesUseCase {

  /**
   * Writes a DEBIT entry on the source wallet and a CREDIT entry on the destination wallet for the
   * given transaction. Both entries are written atomically — if either fails, the entire operation
   * rolls back.
   *
   * @param command write ledger entries command payload.
   */
  void execute(WriteLedgerEntriesCommand command);
}
