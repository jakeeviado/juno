package org.juno.core.domain.service.wallet;

import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.infrastructure.web.dto.wallet.CreateWalletRequestDTO;

/**
 * Domain service contract for creating a new {@link Wallet}
 * <p>
 * This interface defines the boundary between the domain layer and the application layer.
 * </p>
 */
public interface CreateWalletService {
	Wallet createWallet(CreateWalletRequestDTO createWalletRequestDTO);
}
