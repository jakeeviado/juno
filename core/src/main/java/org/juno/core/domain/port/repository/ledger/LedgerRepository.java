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
package org.juno.core.domain.port.repository.ledger;

import java.math.BigDecimal;
import java.util.UUID;
import org.juno.core.domain.entity.ledger.LedgerEntry;

public interface LedgerRepository {

  /**
   * Computes the current balance for a wallet by summing all CREDIT entries and subtracting all
   * DEBIT entries from {@code ledger_entries}.
   *
   * @param walletId the wallet to compute balance for
   * @return the net balance, or {@link BigDecimal#ZERO} if no entries exist
   */
  BigDecimal computeBalanceByWalletId(UUID walletId);

  LedgerEntry save(LedgerEntry entry);
}
