/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.core.domain.enums.ledger;

/**
 * Represents the direction of a ledger entry for a wallet. {@code CREDIT} -funds added to the
 * wallet (increases balance) {@code DEBIT} - funds removed from the wallet (decreases balance)
 */
public enum LedgerEntryType {
  CREDIT,
  DEBIT
}
