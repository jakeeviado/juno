/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.juno.core.infrastructure.gateway.paymongo.constant;

/**
 * Field name constants for PayMongo API request and response payloads.
 *
 * <p>These map directly to the JSON field names used in PayMongo's REST API. All request bodies
 * follow a {@code data.attributes} envelope structure.
 *
 * @see <a href="https://developers.paymongo.com/reference">PayMongo API Reference</a>
 */
public final class PaymongoFields {

  private PaymongoFields() {}

  // Envelope

  /** Top-level wrapper key present in all PayMongo request and response bodies. */
  public static final String DATA = "data";

  /** Nested key under {@link #DATA} containing the resource's actual fields. */
  public static final String ATTRIBUTES = "attributes";

  // Payment Intents

  /**
   * Payment amount in the smallest currency unit (centavos for PHP).
   *
   * @see <a href="https://docs.paymongo.com/reference/the-payment-intent-object">Payment Intent
   *     Resource</a>
   */
  public static final String AMOUNT = "amount";

  /**
   * Three-letter ISO 4217 currency code.
   *
   * @see <a href="https://docs.paymongo.com/reference/the-payment-intent-object">Payment Intent
   *     Resource</a>
   */
  public static final String CURRENCY = "currency";

  /**
   * List of allowed payment method types for this intent (e.g. {@code "card"}, {@code "gcash"}).
   *
   * @see <a href="https://docs.paymongo.com/reference/the-payment-intent-object">Payment Intent
   *     Resource</a>
   */
  public static final String PAYMENT_METHOD_ALLOWED = "payment_method_allowed";
}
