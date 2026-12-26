/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.exception.wallet;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.layers.domain.DomainException;

/** Thrown when a wallet is not found or has been soft-deleted. */
public class WalletNotFoundException extends DomainException {
  public WalletNotFoundException() {
    super(ErrorCode.WALLET_NOT_FOUND);
  }
}
