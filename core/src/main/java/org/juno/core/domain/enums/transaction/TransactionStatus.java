/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.enums.transaction;

/**
 * Defines the lifecycle status of a {@code Transaction}
 *
 * @see org.juno.core.domain.entity.transaction.Transaction
 */
public enum TransactionStatus {
  INITIATED,
  PENDING,
  COMPLETED,
  FAILED,
  REVERSED
}
