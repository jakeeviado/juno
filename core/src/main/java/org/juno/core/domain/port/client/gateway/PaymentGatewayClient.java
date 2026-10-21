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
package org.juno.core.domain.port.client.gateway;

import java.math.BigDecimal;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;

/**
 * Outbound port for interacting with an external payment gateway.
 *
 * <p>Implementations of this interface are responsible for translating domain-level payment
 * requests into gateway-specific API calls.
 */
public interface PaymentGatewayClient {

  /** Creates a payment intent on the external gateway for the given amount. */
  String createPaymentIntent(BigDecimal amount, String currency, String source);

  /** Resolves the gateway provider associated with the given payment source. */
  PaymentGatewayProvider getProvider(String source);
}
