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
package org.juno.core.infrastructure.gateway.stripe.adapter;

import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import org.juno.core.application.command.webhook.PaymentSuccessCommand;
import org.juno.core.application.port.in.webhook.settlement.PaymentSuccessUseCase;
import org.juno.core.application.port.out.webhook.WebhookEventHandler;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.infrastructure.gateway.stripe.constant.StripeEventTypes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

/**
 * Stripe adapter responsible for handling successful payment intent events.
 */
@Component
public class StripePaymentIntentSucceededAdapter implements WebhookEventHandler {

    private static final Logger log = LoggerFactory.getLogger(StripePaymentIntentSucceededAdapter.class);
    private final PaymentSuccessUseCase paymentSuccessUseCase;
    private final ObjectMapper objectMapper;
    private final UUID stripeFloatWalletId;
    private final UUID feeWalletId;

    /**
     * Constructs a new {@link StripePaymentIntentSucceededAdapter}.
     *
     * @param paymentSuccessUseCase use case for executing payment settlement logic
     * @param objectMapper objectMapper instance for JSON deserialization
     * @param stripeFloatWalletId UUID of Stripe's designated float/clearing wallet
     * @param feeWalletId UUID of the platform's designated fee collection wallet
     */
    public StripePaymentIntentSucceededAdapter(
            PaymentSuccessUseCase paymentSuccessUseCase,
            ObjectMapper objectMapper,
            @Value("${stripe.float-wallet-id}") UUID stripeFloatWalletId,
            @Value("${juno.fee-wallet-id}") UUID feeWalletId)
    {
        this.paymentSuccessUseCase = paymentSuccessUseCase;
        this.objectMapper = objectMapper;
        this.stripeFloatWalletId = stripeFloatWalletId;
        this.feeWalletId = feeWalletId;
    }

    /** {@inheritDoc} */
    @Override
    public String provider() {
        return PaymentGatewayProvider.STRIPE.getValue();
    }

    /** {@inheritDoc} */
    @Override
    public String eventType() {
        return StripeEventTypes.PAYMENT_INTENT_SUCCEEDED;
    }

    /**
     * Deserializes the Stripe {@link Event} payload into a {@link PaymentIntent} object and triggers
     * the {@link PaymentSuccessUseCase}.
     *
     * @param webhook the persisted webhook entity containing the raw event payload
     * @throws RuntimeException if JSON parsing or Stripe event object deserialization fails
     */
    @Override
    public void handle(PaymentGatewayWebhook webhook) {
        log.info("Parsing {} for event: {}", StripeEventTypes.PAYMENT_INTENT_SUCCEEDED, webhook.getEventId());
        try {
            Event event = objectMapper.readValue(webhook.getPayload(), Event.class);
            PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer().deserializeUnsafe();
            PaymentSuccessCommand command = new PaymentSuccessCommand(
                    paymentIntent.getId(),
                    stripeFloatWalletId,
                    feeWalletId
            );
            paymentSuccessUseCase.handleSuccessfulPayment(command);
        } catch (EventDataObjectDeserializationException e) {
            throw new RuntimeException(e);
        }
    }
}
