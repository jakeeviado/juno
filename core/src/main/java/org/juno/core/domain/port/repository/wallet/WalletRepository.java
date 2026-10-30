/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.domain.port.repository.wallet;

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
}
