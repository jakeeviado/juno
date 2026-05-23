package org.juno.core.domain.service.wallet;

import org.juno.core.application.command.wallet.CreateWalletCommand;
import org.juno.core.domain.entity.wallet.Wallet;

/**
 * Domain service contract for creating a new {@link Wallet}.
 * <p>
 * This interface defines the boundary between the web layer and the application layer.
 * Callers are expected to construct a {@link CreateWalletCommand} at the web boundary
 * and pass it in, keeping the domain and application layers free of any
 * {@code infrastructure.web} dependencies.
 * */
public interface CreateWalletService {

	/**
	 * Creates and persists a new {@link Wallet} from the given command.
	 *
	 * @param createWalletCommand the command carrying owner, type, and currency
	 * @return the newly created and persisted {@link Wallet}
	 * */
	Wallet createWallet(CreateWalletCommand createWalletCommand);
}
