package org.juno.core.application.usecase.wallet;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.exception.wallet.WalletNotFoundException;
import org.juno.core.domain.port.wallet.WalletRepository;
import org.juno.core.domain.service.wallet.GetWalletDetailsService;

import java.util.UUID;

/**
 * Use case for retrieving the owner's wallet details.
 */
@Service
@Transactional(readOnly = true)
public class GetWalletDetailsUseCase implements GetWalletDetailsService {

	private final WalletRepository walletRepository;

	public GetWalletDetailsUseCase(WalletRepository walletRepository) {
		this.walletRepository = walletRepository;
	}

	/** {@inheritDoc} */
	@Override
	public Wallet getDetails(UUID walletId) {
		return walletRepository.findById(walletId).orElseThrow(() ->
			   new WalletNotFoundException(walletId));
	}
}
