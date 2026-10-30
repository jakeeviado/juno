/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.infrastructure.gateway.stripe.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StripePaymentIntentResponse(
    String id,
    long amount,
    String currency,
    String status,
    @JsonProperty("client_secret") String clientSecret) {}
