/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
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
