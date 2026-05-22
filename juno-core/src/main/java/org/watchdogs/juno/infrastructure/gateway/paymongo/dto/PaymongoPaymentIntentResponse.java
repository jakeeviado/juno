package org.watchdogs.juno.infrastructure.gateway.paymongo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymongoPaymentIntentResponse(Data data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Data(Attributes attributes) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Attributes(
            String id,
            long amount,
            String currency,
            String status,
            @JsonProperty("client_key") String clientKey
    ) {}
}