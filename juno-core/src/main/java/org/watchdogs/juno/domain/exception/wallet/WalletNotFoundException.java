package org.watchdogs.juno.domain.exception.wallet;

/**
 * Thrown when a wallet is not found or has been soft-deleted.
 */
public class WalletNotFoundException extends RuntimeException {
	public WalletNotFoundException(String message) {
		super(message);
	}
}
