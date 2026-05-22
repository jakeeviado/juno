package org.watchdogs.juno.domain.port.gateway;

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
