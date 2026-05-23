package org.juno.core.domain.service.wallet;

import org.juno.core.domain.model.wallet.WalletBalance;

import java.util.UUID;

public interface GetWalletBalanceService {
	WalletBalance getBalance(UUID walletId);
}
