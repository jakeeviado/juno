/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.gateway.paymongo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Root Data Transfer Object for deserializing incoming Paymongo webhook JSON payloads.
 *
 * @param data the wrapped event data containing identifier and attributes
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymongoEventPayload(PaymongoEventData data) {

  /**
   * The id of the payment intent the event is about, which is the gateway reference stored on our
   * transaction. Not {@code data.id}: that is the id of the event itself.
   *
   * @return the payment intent id, or {@code null} if the payload does not carry one
   */
  public String paymentIntentId() {
    if (data == null
        || data.attributes() == null
        || data.attributes().data() == null
        || data.attributes().data().attributes() == null) {
      return null;
    }
    return data.attributes().data().attributes().paymentIntentId();
  }
}
