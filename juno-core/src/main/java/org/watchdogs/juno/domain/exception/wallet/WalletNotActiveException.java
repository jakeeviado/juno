package org.watchdogs.juno.domain.exception.wallet;

import org.watchdogs.juno.domain.enums.wallet.WalletStatus;

import java.util.UUID;

public class WalletNotActiveException extends RuntimeException {
	public WalletNotActiveException(UUID walletId, WalletStatus walletStatus) {
		super(String.format("Wallet %s not active. Current status: %s", walletId, walletStatus));
	}
}
