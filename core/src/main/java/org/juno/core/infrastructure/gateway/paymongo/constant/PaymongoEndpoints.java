/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.core.infrastructure.gateway.paymongo.constant;

/** Utility constant class defining REST API endpoint paths for Paymongo. */
public final class PaymongoEndpoints {

  private PaymongoEndpoints() {}

  /** Endpoint path for Paymongo Payment Intent creation and query operations. */
  public static final String PAYMENT_INTENTS = "/v1/payment_intents";
}
