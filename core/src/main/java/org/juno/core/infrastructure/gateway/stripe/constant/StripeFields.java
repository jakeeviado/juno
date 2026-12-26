/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.gateway.stripe.constant;

/**
 * Field name constants for Stripe API request and response payloads.
 *
 * @see <a href="https://docs.stripe.com/api/payment_intents/create">Stripe API Reference</a>
 */
public final class StripeFields {

  /**
   * Amount intended to be collected by this PaymentIntent
   *
   * @see <a href="https://docs.stripe.com/api/payment_intents/create">Create a PaymentIntent</a>
   */
  public static final String AMOUNT = "amount";

  /**
   * Three-letter ISO currency code, in lowercase
   *
   * @see <a href="https://docs.stripe.com/api/payment_intents/create">Create a PaymentIntent</a>
   */
  public static final String CURRENCY = "currency";

  /**
   * The list of payment method types (for example, a card) that this PaymentIntent can use
   *
   * @see <a href="https://docs.stripe.com/api/payment_intents/create">Create a PaymentIntent</a>
   */
  public static final String PAYMENT_METHOD_TYPES = "payment_method_types[]";
}
