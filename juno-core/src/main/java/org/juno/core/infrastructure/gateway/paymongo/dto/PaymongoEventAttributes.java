/*
 * Juno Core - Payment & Wallet Engine
 * Copyright (C) 2026 Jake Viado
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.juno.core.infrastructure.gateway.paymongo.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Data Transfer Object representing the attribute metadata attached to a Paymongo event.
 *
 * @param type     the internal type name of the resource attribute (e.g. payment.paid)
 * @param liveMode boolean flag indicating if the event originated from a production environment
 * @param data     the nested target resource payload (e.g. payment, checkout_session)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymongoEventAttributes(
        String type,
        @JsonProperty("livemode") boolean liveMode,
        ResourceData data
){
    /**
     * Target resource container inside the webhook event.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ResourceData(
            String id,
            String type,
            ResourceAttributes attributes
    ) {}

    /**
     * Attributes of the underlying resource (e.g., Payment or Checkout Session).
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ResourceAttributes(
            long amount,
            String currency,
            String status,
            @JsonProperty("payment_intent_id") String paymentIntentId
    ) {}
}