/*
 * Juno Core - Payment & Wallet Engine
 * Copyright (C) 2026 Jake Viado (oomkilled)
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
package org.juno.core.infrastructure.gateway.stripe;

/**
 * Field name constants for Stripe API request and response payloads.
 *
 * @see <a href="https://docs.stripe.com/api/payment_intents/create">Stripe API Reference</a>
 */
public final class StripeFields {

    /**
     * Amount intended to be collected by this PaymentIntent
     * @see <a href="https://docs.stripe.com/api/payment_intents/create">Create a PaymentIntent</a>
     **/
    public static final String AMOUNT = "amount";

    /**
     * Three-letter ISO currency code, in lowercase
     * @see <a href="https://docs.stripe.com/api/payment_intents/create">Create a PaymentIntent</a>
     **/
    public static final String CURRENCY = "currency";

    /**
     * The list of payment method types (for example, a card) that this PaymentIntent can use
     * @see <a href="https://docs.stripe.com/api/payment_intents/create">Create a PaymentIntent</a>
     **/
    public static final String PAYMENT_METHOD_TYPES = "payment_method_types[]";
}
