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
package org.juno.core.domain.port.gateway;

import java.math.BigDecimal;

/**
 * Outbound port for interacting with an external payment gateway.
 * <p>
 * Implementations of this interface are responsible for translating
 * domain-level payment requests into gateway-specific API calls.
 * </p>
 */
public interface PaymentGatewayClient {

    /**
     * Creates a payment intent on the external gateway for the given amount.
     *
     * @param amount    the amount to charge; must be positive
     * @param currency  the ISO 4217 currency code (e.g. {@code "PHP"}, {@code "USD"})
     * @param source    the payment method source token provided by the client
     */
    String createPaymentIntent(BigDecimal amount, String currency, String source);
}
