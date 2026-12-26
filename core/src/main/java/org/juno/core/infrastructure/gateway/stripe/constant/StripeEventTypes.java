/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.gateway.stripe.constant;

/**
 * Constants representing supported Stripe webhook event type strings.
 *
 * <p>Used across application and infrastructure layers to route and identify incoming payment
 * gateway notifications.
 */
public final class StripeEventTypes {

  // Prevent instantiation of utility constant class
  private StripeEventTypes() {}

  /** Triggered when a PaymentIntent successfully completes payment. */
  public static final String PAYMENT_INTENT_SUCCEEDED = "payment_intent.succeeded";

  /** Triggered when a PaymentIntent attempts a payment and fails. */
  public static final String PAYMENT_INTENT_PAYMENT_FAILED = "payment_intent.payment_failed";

  /** Triggered when a charge is successfully refunded. */
  public static final String CHARGE_REFUNDED = "charge.refunded";

  /** Triggered when a PaymentMethod is successfully attached to a customer profile. */
  public static final String PAYMENT_METHOD_ATTACHED = "payment_method.attached";
}
