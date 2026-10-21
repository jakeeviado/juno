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
package org.juno.core.application.validator.wallet;

import java.util.UUID;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletType;
import org.juno.core.domain.exception.wallet.DuplicateWalletException;
import org.juno.core.domain.port.repository.wallet.WalletRepository;
import org.springframework.stereotype.Component;

/**
 * Domain validator for {@link Wallet} business rules.
 *
 * <p>Encapsulates invariants that must hold before a wallet operation is allowed to proceed.
 * Depends on {@link WalletRepository} to query existing state.
 */
@Component
public class WalletValidator {
  private final WalletRepository walletRepository;

  public WalletValidator(WalletRepository walletRepository) {
    this.walletRepository = walletRepository;
  }

  /** Validates that no wallet already exists for the given owner, type, and currency. */
  public void validateNoDuplicate(UUID ownerId, WalletType type, Currency currency) {
    if (walletRepository.existsByOwnerIdAndTypeAndCurrency(ownerId, type, currency)) {
      throw new DuplicateWalletException();
    }
  }
}
