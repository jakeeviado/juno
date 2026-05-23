package org.juno.core.infrastructure.persistence.wallet.impl;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletType;
import org.juno.core.domain.port.wallet.WalletRepository;
import org.juno.core.infrastructure.persistence.wallet.WalletJpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * JPA-backed implementation of {@link WalletRepository}.
 * <p>
 * Delegates persistence operations to {@link WalletJpaRepository}.
 * All methods participate in the caller's transaction via {@link Propagation#REQUIRED} —
 * meaning they join an existing transaction if one is active (e.g. from the use case layer),
 * or create a new one if called in isolation.
 * </p>
 */
@Repository
public class WalletRepositoryImpl implements WalletRepository {
	private final WalletJpaRepository walletJpaRepository;

	public WalletRepositoryImpl(WalletJpaRepository walletJpaRepository) {
		this.walletJpaRepository = walletJpaRepository;
	}

	@Transactional(propagation = Propagation.REQUIRED)
	@Override
	public Wallet save(Wallet wallet) {
		return walletJpaRepository.save(wallet);
	}

	@Transactional(readOnly = true, propagation = Propagation.REQUIRED)
	@Override
	public boolean existsByOwnerIdAndTypeAndCurrency(UUID ownerId, WalletType type, Currency currency) {
		return walletJpaRepository.existsByOwnerIdAndTypeAndCurrency(ownerId, type, currency);
	}

	@Override
	public Optional<Wallet> findById(UUID id) {
		return walletJpaRepository.findById(id);
	}
}
