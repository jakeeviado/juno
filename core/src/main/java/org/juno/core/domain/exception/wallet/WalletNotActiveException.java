/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.domain.exception.wallet;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.layers.domain.DomainException;

public class WalletNotActiveException extends DomainException {
  public WalletNotActiveException() {
    super(ErrorCode.WALLET_NOT_ACTIVE);
  }
}
