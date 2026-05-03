package org.watchdogs.juno.domain.service.wallet;

import org.watchdogs.juno.domain.entity.wallet.Wallet;
import org.watchdogs.juno.infrastructure.web.dto.wallet.CreateWalletRequestDTO;

/**
 * Domain service contract for creating a new {@link Wallet}
 * <p>
 * This interface defines the boundary between the domain layer and the application layer.
 * </p>
 */
public interface CreateWalletService {
	Wallet createWallet(CreateWalletRequestDTO createWalletRequestDTO);
}
