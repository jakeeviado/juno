/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.exception.wallet;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.layers.domain.DomainException;

/**
 * Thrown when an attempt is made to create a wallet that already exists for the same owner, type,
 * and currency combination.
 */
public class DuplicateWalletException extends DomainException {
  public DuplicateWalletException() {
    super(ErrorCode.WALLET_ALREADY_EXISTS);
  }
}
