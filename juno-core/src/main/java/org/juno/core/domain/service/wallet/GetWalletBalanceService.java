package org.juno.core.domain.service.wallet;

import org.juno.core.domain.model.wallet.WalletBalance;

import java.util.UUID;

/**
 * Domain service contract for retrieving the computed balance of a {@link org.juno.core.domain.entity.wallet.Wallet}.
 * <p>
 * Balance is not stored directly on the wallet — it is derived by aggregating
 * ledger entries. Implementations are responsible for that aggregation.
 * </p>
 * <p>
 * Do not call the use case implementation directly; depend on this interface instead.
 * </p>
 * */
public interface GetWalletBalanceService {

	/**
	 * Computes and returns the current balance of the wallet identified by the given ID.
	 *
	 * @param walletId the UUID of the wallet whose balance is to be computed
	 * @return a {@link WalletBalance} containing the computed balance and metadata
	 * @throws org.juno.core.domain.exception.wallet.WalletNotFoundException if no wallet exists for the given ID
	 */
	WalletBalance getBalance(UUID walletId);
}
