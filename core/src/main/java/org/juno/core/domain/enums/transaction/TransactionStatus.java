/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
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
