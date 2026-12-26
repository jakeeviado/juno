/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.persistence.ledger.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.juno.core.infrastructure.persistence.ledger.LedgerJpaRepository;

class LedgerRepositoryImplTest {

  private final LedgerJpaRepository jpa = mock(LedgerJpaRepository.class);
  private final LedgerRepositoryImpl repository = new LedgerRepositoryImpl(jpa);

  @Test
  void walletWithNoLedgerEntriesHasZeroBalance() {
    UUID walletId = UUID.randomUUID();
    when(jpa.computeBalanceByWalletId(walletId)).thenReturn(null);

    assertThat(repository.computeBalanceByWalletId(walletId)).isEqualByComparingTo("0");
  }

  @Test
  void returnsLatestBalanceWhenEntriesExist() {
    UUID walletId = UUID.randomUUID();
    when(jpa.computeBalanceByWalletId(walletId)).thenReturn(new BigDecimal("42.50"));

    assertThat(repository.computeBalanceByWalletId(walletId)).isEqualByComparingTo("42.50");
  }
}
