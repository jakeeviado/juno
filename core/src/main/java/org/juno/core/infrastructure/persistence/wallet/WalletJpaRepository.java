/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.persistence.wallet;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/** Spring Data JPA repository for persistent {@link Wallet} storage. */
@Repository
public interface WalletJpaRepository extends JpaRepository<Wallet, UUID> {

  /** Checks if a wallet exists for the given owner, type, and currency. */
  boolean existsByOwnerIdAndTypeAndCurrency(UUID ownerId, WalletType type, Currency currency);

  /** Locks the given wallet rows ({@code SELECT ... FOR UPDATE}) in ascending id order. */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT w FROM Wallet w WHERE w.id IN :ids ORDER BY w.id")
  List<Wallet> lockAllByIdIn(Collection<UUID> ids);
}
