/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.domain.exception.gateway;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.layers.infrastructure.InfrastructureException;

public class PaymentGatewayEmptyResponseException extends InfrastructureException {
  public PaymentGatewayEmptyResponseException() {
    super(ErrorCode.EMPTY_RESPONSE);
  }
}
