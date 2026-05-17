package org.watchdogs.juno.infrastructure.config.wallet;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.watchdogs.juno.application.usecase.wallet.CreateWalletUseCase;
import org.watchdogs.juno.application.usecase.wallet.GetWalletBalanceUseCase;
import org.watchdogs.juno.application.usecase.wallet.GetWalletDetailsUseCase;
import org.watchdogs.juno.domain.factory.wallet.WalletFactory;
import org.watchdogs.juno.domain.port.ledger.LedgerRepository;
import org.watchdogs.juno.domain.port.wallet.WalletRepository;
import org.watchdogs.juno.domain.service.wallet.CreateWalletService;
import org.watchdogs.juno.domain.service.wallet.GetWalletDetailsService;
import org.watchdogs.juno.domain.validator.wallet.WalletValidator;

/**
 * Spring configuration for wallet use case beans.
 * <p>
 * Manually wires {@link WalletFactory}, {@link WalletValidator}, and {@link CreateWalletUseCase}
 * outside of component scanning to keep the domain and application layers free of Spring annotations.
 * The {@link CreateWalletService} bean is registered by interface so dependents receive the
 * correct type without coupling to the implementation class.
 * </p>
 */
@Configuration
public class WalletUseCaseConfig {

	@Bean
	public WalletFactory walletFactory() {
		return new WalletFactory();
	}

	@Bean
	public WalletValidator walletValidator(WalletRepository walletRepository) {
		return new WalletValidator(walletRepository);
	}

	@Bean
	public CreateWalletService createWalletUseCase(WalletRepository walletRepository, WalletValidator walletValidator, WalletFactory walletFactory) {
		return new CreateWalletUseCase(walletRepository, walletValidator, walletFactory);
	}

	@Bean
	public GetWalletBalanceUseCase getWalletBalanceUseCase(WalletRepository walletRepository, LedgerRepository ledgerRepository) {
		return new GetWalletBalanceUseCase(walletRepository, ledgerRepository);
	}

	@Bean
	public GetWalletDetailsUseCase getWalletDetailsUseCase(WalletRepository walletRepository) {
		return  new GetWalletDetailsUseCase(walletRepository);
	}
}
