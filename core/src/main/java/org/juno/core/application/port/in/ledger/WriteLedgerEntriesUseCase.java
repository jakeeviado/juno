/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.juno.core.application.port.in.ledger;

import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;

/** Service contract for writing a double-entry ledger pair for a completed transaction. */
public interface WriteLedgerEntriesUseCase {

  /**
   * Writes a DEBIT entry on the source wallet and a CREDIT entry on the destination wallet for the
   * given transaction. Both entries are written atomically — if either fails, the entire operation
   * rolls back.
   */
  void execute(WriteLedgerEntriesCommand command);
}
