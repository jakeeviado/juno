package org.watchdogs.juno.domain.factory.wallet;

import org.springframework.stereotype.Component;
import org.watchdogs.juno.domain.entity.wallet.Wallet;
import org.watchdogs.juno.domain.enums.wallet.WalletStatus;
import org.watchdogs.juno.infrastructure.web.dto.wallet.CreateWalletRequestDTO;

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
	 * @param dto the incoming wallet creation request
	 * @return a new, unpersisted {@link Wallet} instance
	 */
	public Wallet create(CreateWalletRequestDTO dto) {
		Wallet wallet = new Wallet();
		Date now = Date.from(Instant.now());
		wallet.setOwnerId(dto.getOwnerId());
		wallet.setType(dto.getType());
		wallet.setCurrency(dto.getCurrency());
		wallet.setStatus(WalletStatus.ACTIVE);
		wallet.setCreatedAt(now);
		wallet.setUpdatedAt(now);
		return wallet;
	}
}
