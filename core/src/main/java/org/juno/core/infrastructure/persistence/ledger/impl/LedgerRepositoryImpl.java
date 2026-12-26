/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.persistence.ledger.impl;

import java.math.BigDecimal;
import java.util.UUID;
import org.juno.core.domain.entity.ledger.LedgerEntry;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.infrastructure.persistence.ledger.LedgerJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Spring Data JPA implementation of the outbound {@link LedgerRepository} domain port. */
@Repository
public class LedgerRepositoryImpl implements LedgerRepository {

  private final LedgerJpaRepository ledgerJpaRepository;

  /**
   * Constructs a new {@code LedgerRepositoryImpl} with the given JPA repository dependency.
   *
   * @param ledgerJpaRepository the Spring Data JPA repository for ledger entries
   */
  public LedgerRepositoryImpl(LedgerJpaRepository ledgerJpaRepository) {
    this.ledgerJpaRepository = ledgerJpaRepository;
  }

  @Transactional(readOnly = true, propagation = Propagation.REQUIRED)
  @Override
  public BigDecimal computeBalanceByWalletId(UUID walletId) {
    BigDecimal balance = ledgerJpaRepository.computeBalanceByWalletId(walletId);
    // The query's COALESCE only applies per row; a wallet with no entries returns no row (null).
    return balance != null ? balance : BigDecimal.ZERO;
  }

  @Override
  public LedgerEntry save(LedgerEntry entry) {
    return ledgerJpaRepository.save(entry);
  }
}
