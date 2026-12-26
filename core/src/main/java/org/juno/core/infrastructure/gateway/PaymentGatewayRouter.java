/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.gateway;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Set;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.exception.gateway.UnsupportedPaymentSourceException;
import org.juno.core.domain.port.client.gateway.PaymentGatewayClient;
import org.juno.core.infrastructure.gateway.paymongo.PaymongoPaymentGatewayClient;
import org.juno.core.infrastructure.gateway.stripe.StripePaymentGatewayClient;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Routes payment intent creation to the appropriate gateway implementation based on the requested
 * payment source.
 *
 * <p>This is the bean injected as {@link PaymentGatewayClient} into {@code DepositUseCase}; it does
 * not call any gateway API directly.
 */
@Primary
@Component
public class PaymentGatewayRouter implements PaymentGatewayClient {

  private static final Set<String> STRIPE_SOURCES = Set.of("card");
  private static final Set<String> PAYMONGO_SOURCES = Set.of("gcash", "grab_pay", "paymaya");

  private final PaymongoPaymentGatewayClient paymongoClient;
  private final StripePaymentGatewayClient stripeClient;

  public PaymentGatewayRouter(
      PaymongoPaymentGatewayClient paymongoClient, StripePaymentGatewayClient stripeClient) {
    this.paymongoClient = paymongoClient;
    this.stripeClient = stripeClient;
  }

  @Override
  public PaymentGatewayProvider getProvider(String source) {
    return resolve(source).getProvider(source);
  }

  @Override
  public String createPaymentIntent(BigDecimal amount, String currency, String source) {
    return resolve(source).createPaymentIntent(amount, currency, source);
  }

  private PaymentGatewayClient resolve(String source) {
    String normalized = source.toLowerCase(Locale.ROOT);

    if (STRIPE_SOURCES.contains(normalized)) {
      return stripeClient;
    }
    if (PAYMONGO_SOURCES.contains(normalized)) {
      return paymongoClient;
    }
    throw new UnsupportedPaymentSourceException(source);
  }
}
