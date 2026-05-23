package org.juno.core.domain.exception.wallet;

import org.juno.core.domain.enums.wallet.WalletStatus;

import java.util.UUID;

public class WalletNotActiveException extends RuntimeException {
	public WalletNotActiveException(UUID walletId, WalletStatus walletStatus) {
		super(String.format("Wallet %s not active. Current status: %s", walletId, walletStatus));
	}
}
