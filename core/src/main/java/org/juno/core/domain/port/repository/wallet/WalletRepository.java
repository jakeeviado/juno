/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.port.repository.wallet;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletType;

/** Outbound domain repository port for {@link Wallet} persistence. */
public interface WalletRepository {

  /** Persists a new wallet or updates an existing one. */
  Wallet save(Wallet wallet);

  /** Checks if a wallet exists for the given owner, type, and currency. */
  boolean existsByOwnerIdAndTypeAndCurrency(UUID ownerId, WalletType type, Currency currency);

  /** Finds a wallet by its unique ID. */
  Optional<Wallet> findById(UUID id);

  /**
   * Takes pessimistic write locks on the given wallets until the current transaction ends. Null ids
   * are ignored. Locks are always acquired in ascending id order so concurrent callers cannot
   * deadlock on each other. Must be called inside a transaction.
   */
  void lockAllForUpdate(Collection<UUID> walletIds);
}
