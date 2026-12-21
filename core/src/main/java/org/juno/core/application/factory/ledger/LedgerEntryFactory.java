/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.core.application.factory.ledger;

import java.math.BigDecimal;
import java.util.UUID;
import org.juno.core.domain.entity.ledger.LedgerEntry;
import org.juno.core.domain.enums.ledger.LedgerEntryType;
import org.springframework.stereotype.Component;

/** Factory for constructing immutable {@link LedgerEntry} instances. */
@Component
public class LedgerEntryFactory {

  /**
   * Creates a DEBIT ledger entry representing a reduction in wallet balance. {@code balanceAfter}
   * is computed as {@code balanceBefore - amount}.
   */
  public LedgerEntry createDebit(
      UUID transactionId,
      UUID walletId,
      BigDecimal amount,
      String currency,
      BigDecimal balanceBefore) {
    return LedgerEntry.builder()
        .transactionId(transactionId)
        .walletId(walletId)
        .type(LedgerEntryType.DEBIT)
        .amount(amount)
        .currency(currency)
        .balanceBefore(balanceBefore)
        .balanceAfter(balanceBefore.subtract(amount))
        .build();
  }

  /**
   * Creates a CREDIT ledger entry representing an increase in wallet balance. {@code balanceAfter}
   * is computed as {@code balanceBefore + amount}.
   */
  public LedgerEntry createCredit(
      UUID transactionId,
      UUID walletId,
      BigDecimal amount,
      String currency,
      BigDecimal balanceBefore) {
    return LedgerEntry.builder()
        .transactionId(transactionId)
        .walletId(walletId)
        .type(LedgerEntryType.CREDIT)
        .amount(amount)
        .currency(currency)
        .balanceBefore(balanceBefore)
        .balanceAfter(balanceBefore.add(amount))
        .build();
  }
}
