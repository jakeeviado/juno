/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.exception.transaction;

import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.layers.application.ApplicationException;

public class IdempotencyConflictException extends ApplicationException {

  private final Transaction originalTransaction;

  public IdempotencyConflictException() {
    super(ErrorCode.DUPLICATE_REQUEST);
    this.originalTransaction = null;
  }

  public IdempotencyConflictException(Transaction originalTransaction) {
    super(ErrorCode.DUPLICATE_REQUEST);
    this.originalTransaction = originalTransaction;
  }

  public Transaction getOriginalTransaction() {
    return originalTransaction;
  }
}
