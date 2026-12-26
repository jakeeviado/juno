/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.persistence.wallet.impl;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletType;
import org.juno.core.domain.port.repository.wallet.WalletRepository;
import org.juno.core.infrastructure.persistence.wallet.WalletJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Spring Data JPA implementation of the outbound {@link WalletRepository} domain port. */
@Repository
public class WalletRepositoryImpl implements WalletRepository {
  private final WalletJpaRepository walletJpaRepository;

  /**
   * Constructs a new {@code WalletRepositoryImpl} with the given JPA repository dependency.
   *
   * @param walletJpaRepository the Spring Data JPA repository for wallets
   */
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
  public boolean existsByOwnerIdAndTypeAndCurrency(
      UUID ownerId, WalletType type, Currency currency) {
    return walletJpaRepository.existsByOwnerIdAndTypeAndCurrency(ownerId, type, currency);
  }

  @Override
  public Optional<Wallet> findById(UUID id) {
    return walletJpaRepository.findById(id);
  }

  @Transactional(propagation = Propagation.MANDATORY)
  @Override
  public void lockAllForUpdate(Collection<UUID> walletIds) {
    List<UUID> ids = walletIds.stream().filter(Objects::nonNull).distinct().toList();
    if (!ids.isEmpty()) {
      walletJpaRepository.lockAllByIdIn(ids);
    }
  }
}
