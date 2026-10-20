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
package org.juno.core.infrastructure.gateway;

import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.exception.gateway.UnsupportedPaymentSourceException;
import org.juno.core.domain.port.client.gateway.PaymentGatewayClient;
import org.juno.core.infrastructure.gateway.paymongo.PaymongoPaymentGatewayClient;
import org.juno.core.infrastructure.gateway.stripe.StripePaymentGatewayClient;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Set;

/**
 * Routes payment intent creation to the appropriate gateway implementation
 * based on the requested payment source.
 *
 * <p>This is the bean injected as {@link PaymentGatewayClient} into
 * {@code DepositUseCase}; it does not call any gateway API directly.
 */
@Primary
@Component
public class PaymentGatewayRouter  implements PaymentGatewayClient {

    private static final Set<String> STRIPE_SOURCES = Set.of("card");
    private static final Set<String> PAYMONGO_SOURCES = Set.of("gcash", "grab_pay", "paymaya");

    private final PaymongoPaymentGatewayClient paymongoClient;
    private final StripePaymentGatewayClient stripeClient;

    public PaymentGatewayRouter(PaymongoPaymentGatewayClient paymongoClient, StripePaymentGatewayClient stripeClient) {
        this.paymongoClient = paymongoClient;
        this.stripeClient = stripeClient;
    }

    @Override
    public PaymentGatewayProvider getProvider(String source) {
        return resolve(source).getProvider(source);
    }

    @Override
    public String createPaymentIntent(BigDecimal amount, String currency, String source) {
        return resolve(source).createPaymentIntent(amount, currency, source);
    }

    private PaymentGatewayClient resolve(String source) {
        String normalized = source.toLowerCase(Locale.ROOT);

        if (STRIPE_SOURCES.contains(normalized)) {
            return stripeClient;
        }
        if (PAYMONGO_SOURCES.contains(normalized)) {
            return paymongoClient;
        }
        throw new UnsupportedPaymentSourceException(source);
    }
}
