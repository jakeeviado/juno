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
import org.juno.core.application.command.webhook.PaymentFailureCommand;
import org.juno.core.application.service.webhook.settlement.PaymentFailureService;
import org.juno.core.application.port.in.webhook.settlement.PaymentFailureUseCase;
import org.juno.core.infrastructure.gateway.shared.PaymentGatewayProvider;
import org.juno.core.infrastructure.gateway.stripe.constant.StripeEventTypes;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.application.port.out.webhook.WebhookEventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

/**
 * Stripe adapter responsible for handling payment intent failure events.
 */
@Component
public class StripePaymentIntentFailedAdapter implements WebhookEventHandler {

    private static final Logger log = LoggerFactory.getLogger(StripePaymentIntentFailedAdapter.class);
    private final PaymentFailureUseCase paymentFailureUseCase;
    private final ObjectMapper objectMapper;

    /**
     * Constructs a new {@link StripePaymentIntentFailedAdapter}.
     *
     * @param paymentFailureUseCase use case for processing failed payment transactions
     * @param objectMapper          objectMapper instance for JSON deserialization
     */
    public StripePaymentIntentFailedAdapter(PaymentFailureUseCase paymentFailureUseCase, ObjectMapper objectMapper) {
        this.paymentFailureUseCase = paymentFailureUseCase;
        this.objectMapper = objectMapper;
    }

    /** {@inheritDoc} */
    @Override
    public String provider() {
        return PaymentGatewayProvider.STRIPE.getValue();
    }

    /** {@inheritDoc} */
    @Override
    public String eventType() {
        return StripeEventTypes.PAYMENT_INTENT_PAYMENT_FAILED;
    }

    /**
     * Deserializes the Stripe {@link Event} payload into a {@link PaymentIntent} object and triggers
     * the {@link PaymentFailureService}.
     *
     * @param webhook the persisted webhook entity containing the raw event payload
     * @throws RuntimeException if JSON parsing or Stripe event object deserialization fails
     */
    @Override
    public void handle(PaymentGatewayWebhook webhook) {
        log.info("Parsing {} for event: {}", StripeEventTypes.PAYMENT_INTENT_PAYMENT_FAILED, webhook.getEventId());
        try {
            Event event = objectMapper.readValue(webhook.getPayload(), Event.class);
            PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer().deserializeUnsafe();
            PaymentFailureCommand command = new PaymentFailureCommand(paymentIntent.getId());
            paymentFailureUseCase.handleFailure(command);
        } catch (JacksonException | EventDataObjectDeserializationException e) {
            throw new RuntimeException(e);
        }
    }
}