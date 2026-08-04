/*
 * Juno Core - Payment & Wallet Engine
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
package org.juno.core.infrastructure.gateway.stripe.constant;

/**
 * Constants representing supported Stripe webhook event type strings.
 * <p>
 * Used across application and infrastructure layers to route and identify incoming payment gateway notifications.
 * </p>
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