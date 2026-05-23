package org.juno.core.domain.validator.wallet;

import org.springframework.stereotype.Component;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletType;
import org.juno.core.domain.exception.wallet.DuplicateWalletException;
import org.juno.core.domain.port.wallet.WalletRepository;

import java.util.UUID;

/**
 * Domain validator for {@link Wallet} business rules.
 * <p>
 * Encapsulates invariants that must hold before a wallet operation is allowed to proceed.
 * Depends on {@link WalletRepository} to query existing state.
 * </p>
 */
@Component
public class WalletValidator {
	private final WalletRepository walletRepository;

	public WalletValidator(WalletRepository walletRepository) {
		this.walletRepository = walletRepository;
	}

	/**
	 * Validates that no wallet already exists for the given owner, type, and currency.
	 */
	public void validateNoDuplicate(UUID ownerId, WalletType type, Currency currency) {
		if (walletRepository.existsByOwnerIdAndTypeAndCurrency(ownerId, type, currency)) {
			throw new DuplicateWalletException(String.format("Owner %s already has a %s wallet in %s", ownerId, type, currency));
		}
	}
}
