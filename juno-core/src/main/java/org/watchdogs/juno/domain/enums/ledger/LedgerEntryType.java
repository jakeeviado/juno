package org.watchdogs.juno.domain.enums.ledger;

/**
 * Represents the direction of a ledger entry for a wallet.
 * {@code CREDIT} -funds added to the wallet (increases balance)
 * {@code DEBIT} - funds removed from the wallet (decreases balance)
 */
public enum LedgerEntryType {
	CREDIT,
	DEBIT
}
