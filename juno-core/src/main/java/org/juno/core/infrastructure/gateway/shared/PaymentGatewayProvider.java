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
package org.juno.core.infrastructure.gateway.shared;

import lombok.Getter;

/**
 * Enumeration representing supported payment gateway providers across the system.
 * <p>
 * Used across application and infrastructure layers to identify, route, and persist provider-specific
 * transactions, webhooks, and gateway adapter configurations.
 * </p>
 */
@Getter
public enum PaymentGatewayProvider {

    /** Paymongo payment gateway integration. */
    PAYMONGO("paymongo"),

    /** Stripe payment gateway integration. */
    STRIPE("stripe");

    /** The lowercase string representation of the provider used in persistence and external routing keys*/
    private final String value;

    /**
     * Constructs a {@link PaymentGatewayProvider} enum constant with its mapped string value.
     * @param value the string representation of the payment gateway provider
     */
    PaymentGatewayProvider(String value) {
        this.value = value;
    }
}
