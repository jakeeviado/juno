/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.infrastructure.gateway.paymongo.constant;

/** Utility constant class defining REST API endpoint paths for Paymongo. */
public final class PaymongoEndpoints {

  private PaymongoEndpoints() {}

  /** Endpoint path for Paymongo Payment Intent creation and query operations. */
  public static final String PAYMENT_INTENTS = "/v1/payment_intents";
}
