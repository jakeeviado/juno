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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentMethod;
import org.juno.core.application.command.webhook.PaymentMethodAttachedCommand;
import org.juno.core.application.service.webhook.settlement.PaymentMethodAttachedService;
import org.juno.core.application.port.in.webhook.settlement.PaymentMethodAttachedUseCase;
import org.juno.core.infrastructure.gateway.shared.PaymentGatewayProvider;
import org.juno.core.infrastructure.gateway.stripe.constant.StripeEventTypes;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.application.port.out.webhook.WebhookEventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Stripe adapter responsible for handling payment method attachment events.
 */
@Component
public class StripePaymentMethodAttachedAdapter implements WebhookEventHandler {

    private static final Logger log = LoggerFactory.getLogger(StripePaymentMethodAttachedAdapter.class);
    private final PaymentMethodAttachedUseCase paymentMethodAttachedUseCase;
    private final ObjectMapper objectMapper;

    /**
     * Constructs a new {@link StripePaymentMethodAttachedAdapter}.
     *
     * @param paymentMethodAttachedUseCase use case for handling payment method attachment workflows
     * @param objectMapper                 objectMapper instance for JSON deserialization
     */
    public StripePaymentMethodAttachedAdapter(PaymentMethodAttachedUseCase paymentMethodAttachedUseCase, ObjectMapper objectMapper) {
        this.paymentMethodAttachedUseCase = paymentMethodAttachedUseCase;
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
        return StripeEventTypes.PAYMENT_METHOD_ATTACHED;
    }

    /**
     * Deserializes the Stripe {@link Event} payload into a {@link PaymentMethod} object and triggers
     * the {@link PaymentMethodAttachedService}.
     *
     * @param webhook the persisted webhook entity containing the raw event payload
     * @throws RuntimeException if JSON parsing or Stripe event object deserialization fails
     */
    @Override
    public void handle(PaymentGatewayWebhook webhook) {
        log.info("Parsing {} for event: {}", StripeEventTypes.PAYMENT_METHOD_ATTACHED, webhook.getEventId());
        try {
            Event event = objectMapper.readValue(webhook.getPayload(), Event.class);
            PaymentMethod paymentMethod = (PaymentMethod) event.getDataObjectDeserializer().deserializeUnsafe();
            String brand = paymentMethod.getCard() != null ? paymentMethod.getCard().getBrand() : "n/a";
            String last4 = paymentMethod.getCard() != null ? paymentMethod.getCard().getLast4() : "n/a";
            PaymentMethodAttachedCommand command = new PaymentMethodAttachedCommand(
                    paymentMethod.getId(),
                    paymentMethod.getCustomer(),
                    brand,
                    last4
            );
            paymentMethodAttachedUseCase.handlePaymentMethodAttached(command);
        } catch (JsonProcessingException | EventDataObjectDeserializationException e) {
            throw new RuntimeException(e);
        }
    }
}