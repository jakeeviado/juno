/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.exception.gateway;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.layers.infrastructure.InfrastructureException;

public class UnsupportedPaymentSourceException extends InfrastructureException {

  private final String source;

  public UnsupportedPaymentSourceException(String source) {
    super(ErrorCode.UNSUPPORTED_PAYMENT_SOURCE);
    this.source = source;
  }
}
