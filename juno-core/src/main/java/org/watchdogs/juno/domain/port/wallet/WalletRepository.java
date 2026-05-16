package org.watchdogs.juno.domain.port.wallet;

import org.watchdogs.juno.domain.entity.wallet.Wallet;
import org.watchdogs.juno.domain.enums.wallet.Currency;
import org.watchdogs.juno.domain.enums.wallet.WalletType;

import java.util.Optional;
import java.util.UUID;

/**
 * Port interface defining persistence operations for {@link Wallet}
 * <p>
 * The domain and application layers depend only on this port interface.
 * Implementations are provided inside the infrastructure layer.
 * </p>
 */
public interface WalletRepository {

	/**
	 * Persists a new wallet or updates an existing one.
	 */
	Wallet save(Wallet wallet);

	/**
	 * Checks whether a wallet already exists for the given owner, type, and currency combination.
	 * Used to enforce the no-duplicate-wallet business rule.
	 */
	boolean existsByOwnerIdAndTypeAndCurrency(UUID ownerId, WalletType type, Currency currency);

	Optional<Wallet> findById(UUID id);
}
