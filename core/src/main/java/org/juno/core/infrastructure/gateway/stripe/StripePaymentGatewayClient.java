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
package org.juno.core.infrastructure.gateway.stripe;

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

import java.math.BigDecimal;

import static org.springframework.http.HttpHeaders.AUTHORIZATION;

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
            RestClient stripeRestClient,
            @Value("${stripe.secret-key}") String secretKey)
    {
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

        StripePaymentIntentResponse response = restClient.post()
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
