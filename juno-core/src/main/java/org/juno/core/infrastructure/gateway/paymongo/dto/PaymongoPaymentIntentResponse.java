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
 * Data Transfer Object representing the API response from Paymongo Payment Intent operations.
 *
 * @param data the wrapped payment intent data container
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymongoPaymentIntentResponse(Data data) {

    /**
     * Data wrapper container for Paymongo Payment Intent attributes.
     *
     * @param attributes payment intent details including amounts, currency, and status
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Data(Attributes attributes) {}

    /**
     * Detailed attribute fields representing the state of a Paymongo Payment Intent.
     *
     * @param id        the unique identifier of the payment intent
     * @param amount    the transaction amount represented in the smallest currency unit (e.g. cents/centavos)
     * @param currency  the 3-letter ISO currency code (e.g. PHP)
     * @param status    the current payment status (e.g. {@code succeeded}, {@code awaiting_payment_method})
     * @param clientKey secret client key used by frontend SDKs to attach payment methods
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Attributes(
            String id,
            long amount,
            String currency,
            String status,
            @JsonProperty("client_key") String clientKey
    ) {}
}