package org.juno.core.application.usecase.wallet;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.factory.wallet.WalletFactory;
import org.juno.core.domain.port.wallet.WalletRepository;
import org.juno.core.domain.service.wallet.CreateWalletService;
import org.juno.core.domain.validator.wallet.WalletValidator;
import org.juno.core.infrastructure.web.dto.wallet.CreateWalletRequestDTO;

/**
 * Use case for creating a new {@link Wallet}.
 * <p>
 * Orchestrates duplicate validation, wallet construction, and persistence
 * as a single atomic operation. The entire method runs within one transaction -
 * if persistence fails, the validation and construction are rolled back.
 * </p>
 * <p>
 * Do not inject or call this class directly, depend on {@link CreateWalletService} instead.
 * Bean wiring is handled in {@code WalletUseCaseConfig}.
 * </p>
 */
@Service
@Transactional
public class CreateWalletUseCase implements CreateWalletService {
	private final WalletRepository walletRepository;
	private final WalletValidator walletValidator;
	private final WalletFactory walletFactory;

	public CreateWalletUseCase(WalletRepository walletRepository, WalletValidator walletValidator, WalletFactory walletFactory) {
		this.walletRepository = walletRepository;
		this.walletValidator = walletValidator;
		this.walletFactory = walletFactory;
	}

	@Override
	public Wallet createWallet(CreateWalletRequestDTO dto) {
		walletValidator.validateNoDuplicate(dto.getOwnerId(), dto.getType(), dto.getCurrency());
		Wallet wallet = walletFactory.create(dto);
		return walletRepository.save(wallet);
	}
}
