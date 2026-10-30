/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.domain.exception.wallet;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.layers.domain.DomainException;

public class WalletCurrencyMismatchException extends DomainException {
  public WalletCurrencyMismatchException() {
    super(ErrorCode.CURRENCY_MISMATCH);
  }
}
