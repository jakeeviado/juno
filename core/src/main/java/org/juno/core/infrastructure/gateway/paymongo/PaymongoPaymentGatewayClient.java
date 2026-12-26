/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.gateway.paymongo;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.exception.gateway.PaymentGatewayEmptyResponseException;
import org.juno.core.domain.port.client.gateway.PaymentGatewayClient;
import org.juno.core.infrastructure.gateway.paymongo.constant.PaymongoEndpoints;
import org.juno.core.infrastructure.gateway.paymongo.constant.PaymongoFields;
import org.juno.core.infrastructure.gateway.paymongo.dto.PaymongoPaymentIntentResponse;
import org.juno.core.infrastructure.gateway.shared.MoneyUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * PayMongo implementation of {@link PaymentGatewayClient}.
 *
 * <p>Communicates with the PayMongo REST API using HTTP Basic authentication, with the secret key
 * as the username and an empty password.
 *
 * @see <a href="https://developers.paymongo.com/reference">PayMongo API Reference</a>
 */
@Component
public class PaymongoPaymentGatewayClient implements PaymentGatewayClient {

  private final RestClient restClient;
  private final String authHeader;

  /**
   * @param paymongoRestClient pre-configured {@link RestClient} with PayMongo base URL
   * @param secretKey PayMongo secret key injected from {@code paymongo.secret-key}
   */
  public PaymongoPaymentGatewayClient(
      RestClient paymongoRestClient, @Value("${paymongo.secret-key}") String secretKey) {
    this.restClient = paymongoRestClient;
    this.authHeader = "Basic " + HttpHeaders.encodeBasicAuth(secretKey, "", StandardCharsets.UTF_8);
  }

  @Override
  public PaymentGatewayProvider getProvider(String source) {
    return PaymentGatewayProvider.PAYMONGO;
  }

  /**
   * Creates a PayMongo Payment Intent for the given amount, currency, and payment source.
   *
   * <p>Amount is converted to the smallest currency unit (centavos for PHP) before being sent to
   * the API.
   *
   * @param amount payment amount in major currency units (e.g. {@code 100.00} for ₱100)
   * @param currency ISO 4217 currency code (e.g. {@code "PHP"})
   * @param source payment method type (e.g. {@code "card"}, {@code "gcash"})
   * @return the created Payment Intent ID
   * @throws PaymentGatewayEmptyResponseException if PayMongo returns an empty response
   * @see <a href="https://developers.paymongo.com/reference/create-a-paymentintent">Create a
   *     Payment Intent</a>
   */
  @Override
  public String createPaymentIntent(BigDecimal amount, String currency, String source) {
    long centavos = MoneyUtils.toSmallestUnit(amount);

    Map<String, Object> body =
        Map.of(
            PaymongoFields.DATA,
            Map.of(PaymongoFields.ATTRIBUTES, buildAttributes(centavos, currency, source)));

    PaymongoPaymentIntentResponse response =
        restClient
            .post()
            .uri(PaymongoEndpoints.PAYMENT_INTENTS)
            .header(AUTHORIZATION, authHeader)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .retrieve()
            .body(PaymongoPaymentIntentResponse.class);

    if (response == null) {
      throw new PaymentGatewayEmptyResponseException();
    }

    return response.data().id();
  }

  /**
   * @param centavos amount in centavos
   * @param currency ISO 4217 currency code
   * @param source payment method type, normalized to lowercase
   * @return attributes map for the request payload
   */
  private Map<String, Object> buildAttributes(long centavos, String currency, String source) {
    return Map.of(
        PaymongoFields.AMOUNT, centavos,
        PaymongoFields.CURRENCY, currency,
        PaymongoFields.PAYMENT_METHOD_ALLOWED, List.of(source.toLowerCase()));
  }
}
