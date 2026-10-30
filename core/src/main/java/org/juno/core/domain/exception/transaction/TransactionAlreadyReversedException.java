/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.domain.exception.transaction;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.layers.domain.DomainException;

public class TransactionAlreadyReversedException extends DomainException {
  public TransactionAlreadyReversedException() {
    super(ErrorCode.TRANSACTION_ALREADY_REVERSED);
  }
}
