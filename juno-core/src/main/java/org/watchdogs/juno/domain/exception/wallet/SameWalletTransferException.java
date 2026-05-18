package org.watchdogs.juno.domain.exception.wallet;

import java.util.UUID;

public class SameWalletTransferException extends RuntimeException {
	public SameWalletTransferException(UUID walletId) {
		super(String.format("Source and target wallet cannot be the same: %s", walletId));
	}
}
