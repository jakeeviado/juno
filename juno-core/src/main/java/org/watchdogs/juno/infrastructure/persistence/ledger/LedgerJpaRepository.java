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
        SELECT COALESCE(SUM(CASE WHEN le.type = 'CREDIT' THEN le.amount ELSE -le.amount END), 0)
        FROM LedgerEntry le
        WHERE le.walletId = :walletId
     """)
	BigDecimal computeBalanceByWalletId(UUID walletId);
}
