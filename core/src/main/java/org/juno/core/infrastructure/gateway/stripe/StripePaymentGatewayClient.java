/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.gateway.stripe;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;

import java.math.BigDecimal;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.exception.gateway.PaymentGatewayEmptyResponseException;
import org.juno.core.domain.port.client.gateway.PaymentGatewayClient;
import org.juno.core.infrastructure.gateway.shared.MoneyUtils;
import org.juno.core.infrastructure.gateway.stripe.constant.StripeEndpoints;
import org.juno.core.infrastructure.gateway.stripe.constant.StripeFields;
import org.juno.core.infrastructure.gateway.stripe.dto.StripePaymentIntentResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

/**
 * Stripe implementation of {@link PaymentGatewayClient}.
 *
 * <p>Communicates with the Stripe REST API using
 */
@Component
public class StripePaymentGatewayClient implements PaymentGatewayClient {

  private final RestClient restClient;
  private final String authHeader;

  public StripePaymentGatewayClient(
      RestClient stripeRestClient, @Value("${stripe.secret-key}") String secretKey) {
    this.restClient = stripeRestClient;
    this.authHeader = "Bearer " + secretKey;
  }

  @Override
  public PaymentGatewayProvider getProvider(String source) {
    return PaymentGatewayProvider.STRIPE;
  }

  @Override
  public String createPaymentIntent(BigDecimal amount, String currency, String source) {
    long centavos = MoneyUtils.toSmallestUnit(amount);

    MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
    body.add(StripeFields.AMOUNT, String.valueOf(centavos));
    body.add(StripeFields.CURRENCY, currency.toLowerCase());
    body.add(StripeFields.PAYMENT_METHOD_TYPES, source.toLowerCase());

    StripePaymentIntentResponse response =
        restClient
            .post()
            .uri(StripeEndpoints.PAYMENT_INTENTS)
            .header(AUTHORIZATION, authHeader)
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(body)
            .retrieve()
            .body(StripePaymentIntentResponse.class);

    if (response == null) {
      throw new PaymentGatewayEmptyResponseException();
    }

    return response.id();
  }
}
