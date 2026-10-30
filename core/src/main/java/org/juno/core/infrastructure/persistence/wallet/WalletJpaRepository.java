/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.infrastructure.persistence.wallet;

import java.util.UUID;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Spring Data JPA repository for persistent {@link Wallet} storage. */
@Repository
public interface WalletJpaRepository extends JpaRepository<Wallet, UUID> {

  /** Checks if a wallet exists for the given owner, type, and currency. */
  boolean existsByOwnerIdAndTypeAndCurrency(UUID ownerId, WalletType type, Currency currency);
}
