/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.gateway.paymongo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Data Transfer Object representing the attribute metadata attached to a Paymongo event.
 *
 * @param type the internal type name of the resource attribute (e.g. payment.paid)
 * @param liveMode boolean flag indicating if the event originated from a production environment
 * @param data the nested target resource payload (e.g. payment, checkout_session)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymongoEventAttributes(
    String type, @JsonProperty("livemode") boolean liveMode, ResourceData data) {
  /** Target resource container inside the webhook event. */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public record ResourceData(String id, String type, ResourceAttributes attributes) {}

  /** Attributes of the underlying resource (e.g., Payment or Checkout Session). */
  @JsonIgnoreProperties(ignoreUnknown = true)
  public record ResourceAttributes(
      long amount,
      String currency,
      String status,
      @JsonProperty("payment_intent_id") String paymentIntentId) {}
}
