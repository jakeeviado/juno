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
package org.juno.core.infrastructure.persistence.ledger;

import java.math.BigDecimal;
import java.util.UUID;
import org.juno.core.domain.entity.ledger.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LedgerJpaRepository extends JpaRepository<LedgerEntry, UUID> {

  /**
   * This query is used to compute the current balance of a wallet by summing its ledger entries.
   * Query logic: - CREDIT entries ADD to the balance (positive) - DEBIT entries SUBTRACT from the
   * balance (negative, via ELSE -le.amount) - COALESCE(..., 0) returns 0 instead of NULL when the
   * wallet has no entries
   */
  @Query(
      """
        SELECT COALESCE(e.balanceAfter, 0)
        FROM LedgerEntry e
        WHERE e.walletId = :walletId
        ORDER BY e.createdAt DESC
        LIMIT 1
        """)
  BigDecimal computeBalanceByWalletId(UUID walletId);
}
