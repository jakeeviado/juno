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
