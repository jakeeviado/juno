/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.port.repository.ledger;

import java.math.BigDecimal;
import java.util.UUID;
import org.juno.core.domain.entity.ledger.LedgerEntry;

/** Outbound domain repository port for managing ledger entries and balance computations. */
public interface LedgerRepository {

  /**
   * Computes the current balance for a wallet by summing all CREDIT entries and subtracting all
   * DEBIT entries.
   */
  BigDecimal computeBalanceByWalletId(UUID walletId);

  /*** Persists a ledger entry. */
  LedgerEntry save(LedgerEntry entry);
}
