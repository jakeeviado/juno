/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.exception.transaction;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.layers.domain.DomainException;

public class TransactionAlreadyReversedException extends DomainException {
  public TransactionAlreadyReversedException() {
    super(ErrorCode.TRANSACTION_ALREADY_REVERSED);
  }
}
