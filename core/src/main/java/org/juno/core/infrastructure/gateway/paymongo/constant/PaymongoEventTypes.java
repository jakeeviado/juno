/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.core.infrastructure.gateway.paymongo.constant;

/**
 * Constants representing supported Paymongo webhook event type strings.
 *
 * <p>Used across infrastructure adapters to identify and route incoming Paymongo payment
 * notifications.
 */
public final class PaymongoEventTypes {

  // Prevent instantiation of utility constant class
  private PaymongoEventTypes() {}

  /** Triggered when a payment attempt successfully completes. */
  public static final String PAYMENT_PAID = "payment.paid";

  /** Triggered when a payment attempt fails. */
  public static final String PAYMENT_FAILED = "payment.failed";
}
