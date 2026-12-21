/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.core.infrastructure.gateway.stripe.constant;

/** Utility constant class defining REST API endpoint paths for Stripe. */
public final class StripeEndpoints {

  // Prevent instantiation of utility constant class
  private StripeEndpoints() {}

  /** Endpoint path for Stripe Payment Intent creation and management operations */
  public static final String PAYMENT_INTENTS = "/v1/payment_intents";
}
