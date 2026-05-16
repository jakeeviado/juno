package org.watchdogs.juno.domain.service.wallet;

import org.watchdogs.juno.domain.entity.wallet.Wallet;

import java.util.UUID;

public interface GetWalletDetailsService {
	Wallet getDetails(UUID walletId);
}
