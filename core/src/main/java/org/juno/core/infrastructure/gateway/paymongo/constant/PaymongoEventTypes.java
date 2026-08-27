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
package org.juno.core.infrastructure.gateway.paymongo.constant;

/**
 * Constants representing supported Paymongo webhook event type strings.
 * <p>
 * Used across infrastructure adapters to identify and route incoming Paymongo payment notifications.
 * </p>
 */
public final class PaymongoEventTypes {

    // Prevent instantiation of utility constant class
    private PaymongoEventTypes() {}

    /** Triggered when a payment attempt successfully completes. */
    public static final String PAYMENT_PAID = "payment.paid";

    /** Triggered when a payment attempt fails. */
    public static final String PAYMENT_FAILED = "payment.failed";

}
