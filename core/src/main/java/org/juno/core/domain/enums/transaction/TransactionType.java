/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.domain.enums.transaction;

/**
 * Classifies the nature of a {@code Transaction}.
 *
 * @see org.juno.core.domain.entity.transaction.Transaction
 */
public enum TransactionType {
  DEPOSIT,
  WITHDRAWAL,
  TRANSFER,
  REVERSAL
}
