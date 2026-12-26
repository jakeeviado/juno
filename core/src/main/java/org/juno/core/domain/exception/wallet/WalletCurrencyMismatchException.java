/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.exception.wallet;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.layers.domain.DomainException;

public class WalletCurrencyMismatchException extends DomainException {
  public WalletCurrencyMismatchException() {
    super(ErrorCode.CURRENCY_MISMATCH);
  }
}
