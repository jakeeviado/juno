/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.persistence.ledger;

import java.math.BigDecimal;
import java.util.UUID;
import org.juno.core.domain.entity.ledger.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * Spring Data JPA repository for persistent {@link LedgerEntry} storage and custom query execution.
 */
public interface LedgerJpaRepository extends JpaRepository<LedgerEntry, UUID> {

  /**
   * Computes the current balance of a wallet by retrieving the most recent ledger entry's balance.
   *
   * <p>Returns {@code null} if no ledger entries exist for the wallet (COALESCE only applies to an
   * existing row). Go through {@code LedgerRepository}, which maps that case to zero.
   *
   * @param walletId the unique identifier of the wallet
   * @return the latest balance, or {@code null} when the wallet has no entries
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
