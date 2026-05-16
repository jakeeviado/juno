package org.watchdogs.juno.domain.service.wallet;

import org.watchdogs.juno.domain.model.wallet.WalletBalance;

import java.util.UUID;

public interface GetWalletBalanceService {
	WalletBalance getBalance(UUID walletId);
}
