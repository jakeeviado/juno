/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.juno.core.infrastructure.persistence.wallet.impl;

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
}
