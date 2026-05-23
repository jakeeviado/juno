package org.juno.core.domain.service.wallet;

import org.juno.core.domain.entity.wallet.Wallet;

import java.util.UUID;

/**
 * Domain service contract for retrieving the details of a {@link Wallet}.
 * <p>
 * This interface defines the boundary between the web layer and the application layer
 * for wallet detail lookups.
 * </p>
 * <p>
 * Do not call the use case implementation directly; depend on this interface instead.
 * </p>
 * */
public interface GetWalletDetailsService {

	/**
	 * Retrieves the wallet identified by the given ID.
	 *
	 * @param walletId the UUID of the wallet to retrieve
	 * @return the {@link Wallet} matching the given ID
	 * @throws org.juno.core.domain.exception.wallet.WalletNotFoundException if no wallet exists for the given ID
	 */
	Wallet getDetails(UUID walletId);
}
