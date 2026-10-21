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
    return ledgerJpaRepository.computeBalanceByWalletId(walletId);
  }

  @Override
  public LedgerEntry save(LedgerEntry entry) {
    return ledgerJpaRepository.save(entry);
  }
}
