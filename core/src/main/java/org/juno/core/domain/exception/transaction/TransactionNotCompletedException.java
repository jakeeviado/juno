/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.core.domain.exception.transaction;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.layers.domain.DomainException;

public class TransactionNotCompletedException extends DomainException {
  public TransactionNotCompletedException() {
    super(ErrorCode.TRANSACTION_NOT_COMPLETED);
  }
}
