package org.watchdogs.juno.application.usecase.wallet;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.watchdogs.juno.domain.entity.wallet.Wallet;
import org.watchdogs.juno.domain.exception.wallet.WalletNotFoundException;
import org.watchdogs.juno.domain.port.wallet.WalletRepository;
import org.watchdogs.juno.domain.service.wallet.GetWalletDetailsService;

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

	@Override
	public Wallet getDetails(UUID walletId) {
		return walletRepository.findById(walletId).orElseThrow(() ->
			   new WalletNotFoundException(String.format("Wallet %s not found", walletId)));
	}
}
