package org.juno.core.domain.service.wallet;

import org.juno.core.domain.entity.wallet.Wallet;

import java.util.UUID;

public interface GetWalletDetailsService {
	Wallet getDetails(UUID walletId);
}
