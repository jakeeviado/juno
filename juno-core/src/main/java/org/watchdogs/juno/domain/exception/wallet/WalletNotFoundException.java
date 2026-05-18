package org.watchdogs.juno.domain.exception.wallet;

import java.util.UUID;

/**
 * Thrown when a wallet is not found or has been soft-deleted.
 */
public class WalletNotFoundException extends RuntimeException {
	public WalletNotFoundException(UUID walletId) {
		super(String.format("Wallet %s not found", walletId));
	}
}
