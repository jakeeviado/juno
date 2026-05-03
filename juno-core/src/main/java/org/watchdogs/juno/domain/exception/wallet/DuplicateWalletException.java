package org.watchdogs.juno.domain.exception.wallet;

/**
 * Thrown when an attempt is made to create a wallet that already exists
 * for the same owner, type, and currency combination.
 */
public class DuplicateWalletException extends RuntimeException {
	public DuplicateWalletException(String message) {
		super(message);
	}
}
