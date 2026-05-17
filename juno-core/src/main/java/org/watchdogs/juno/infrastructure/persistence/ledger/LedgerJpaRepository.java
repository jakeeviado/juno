package org.watchdogs.juno.infrastructure.persistence.ledger;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.watchdogs.juno.domain.entity.ledger.LedgerEntry;

import java.math.BigDecimal;
import java.util.UUID;


public interface LedgerJpaRepository extends JpaRepository<LedgerEntry, UUID> {

	/**
	 * This query is used to compute the current balance of a wallet by summing its ledger entries.
	 * Query logic:
	 *   - CREDIT entries ADD to the balance (positive)
	 *   - DEBIT entries SUBTRACT from the balance (negative, via ELSE -le.amount)
	 *   - COALESCE(..., 0) returns 0 instead of NULL when the wallet has no entries
	 */
	@Query("""
        SELECT COALESCE(e.balanceAfter, 0)
        FROM LedgerEntry e
        WHERE e.walletId = :walletId
        ORDER BY e.createdAt DESC
        LIMIT 1
        """)
	BigDecimal computeBalanceByWalletId(UUID walletId);
}
