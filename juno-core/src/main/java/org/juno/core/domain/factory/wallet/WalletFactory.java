package org.juno.core.domain.factory.wallet;

import org.juno.core.application.command.wallet.CreateWalletCommand;
import org.springframework.stereotype.Component;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.enums.wallet.WalletStatus;

import java.time.Instant;
import java.util.Date;

/**
 * Factory responsible for constructing new {@link Wallet} instances.
 * <p>
 * Centralizes wallet creation logic so that defaults (e.g. {@link WalletStatus#ACTIVE},
 * timestamps) are applied consistently and the use case stays free of construction details.
 * </p>
 */
@Component
public class WalletFactory {

	/**
	 * Creates a new {@link Wallet} from the given request, with status defaulted to
	 * {@link WalletStatus#ACTIVE} and timestamps set to the current time.
	 *
	 * @param createWalletCommand the incoming wallet creation request
	 * @return a new, unpersisted {@link Wallet} instance
	 */
	public Wallet create(CreateWalletCommand createWalletCommand) {
		Wallet wallet = new Wallet();
		Date now = Date.from(Instant.now());
		wallet.setOwnerId(createWalletCommand.ownerId());
		wallet.setType(createWalletCommand.type());
		wallet.setCurrency(createWalletCommand.currency());
		wallet.setStatus(WalletStatus.ACTIVE);
		wallet.setCreatedAt(now);
		wallet.setUpdatedAt(now);
		return wallet;
	}
}
