/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.validator.wallet;

import java.util.UUID;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletType;
import org.juno.core.domain.exception.wallet.DuplicateWalletException;
import org.juno.core.domain.port.repository.wallet.WalletRepository;

/**
 * Domain validator for {@link Wallet} business rules.
 *
 * <p>Encapsulates invariants that must hold before a wallet operation is allowed to proceed.
 * Depends on {@link WalletRepository} to query existing state.
 */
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
