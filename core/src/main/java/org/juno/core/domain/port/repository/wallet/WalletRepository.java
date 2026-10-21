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
package org.juno.core.domain.port.repository.wallet;

import java.util.Optional;
import java.util.UUID;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletType;

/**
 * Port interface defining persistence operations for {@link Wallet}
 *
 * <p>The domain and application layers depend only on this port interface. Implementations are
 * provided inside the infrastructure layer.
 */
public interface WalletRepository {

  /** Persists a new wallet or updates an existing one. */
  Wallet save(Wallet wallet);

  /**
   * Checks whether a wallet already exists for the given owner, type, and currency combination.
   * Used to enforce the no-duplicate-wallet business rule.
   */
  boolean existsByOwnerIdAndTypeAndCurrency(UUID ownerId, WalletType type, Currency currency);

  Optional<Wallet> findById(UUID id);
}
