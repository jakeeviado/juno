/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.gateway.paymongo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Data Transfer Object representing the API response from Paymongo Payment Intent operations.
 *
 * @param data the wrapped payment intent data container
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymongoPaymentIntentResponse(Data data) {

  /**
   * Data wrapper container for Paymongo Payment Intent attributes.
   *
   * @param id the unique identifier of the payment intent (e.g. pi_123456)
   * @param type the resource type (e.g. payment_intent)
   * @param attributes payment intent details including amounts, currency, and status
   */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public record Data(String id, String type, Attributes attributes) {}

  /**
   * Detailed attribute fields representing the state of a Paymongo Payment Intent.
   *
   * @param amount the transaction amount represented in the smallest currency unit (e.g. centavos)
   * @param currency the 3-letter ISO currency code (e.g. PHP)
   * @param status the current payment status (e.g. {@code succeeded}, {@code
   *     awaiting_payment_method})
   * @param clientKey secret client key used by frontend SDKs to attach payment methods
   */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public record Attributes(
      long amount, String currency, String status, @JsonProperty("client_key") String clientKey) {}
}
