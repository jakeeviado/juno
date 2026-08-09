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
package org.juno.core.infrastructure.gateway.paymongo.adapter;

import org.juno.core.application.command.webhook.PaymentFailureCommand;
import org.juno.core.application.service.webhook.settlement.PaymentFailureService;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.application.port.out.webhook.WebhookEventHandler;
import org.juno.core.application.port.in.webhook.settlement.PaymentFailureUseCase;
import org.juno.core.infrastructure.gateway.paymongo.constant.PaymongoEventTypes;
import org.juno.core.infrastructure.gateway.paymongo.dto.PaymongoEventPayload;
import org.juno.core.infrastructure.gateway.shared.PaymentGatewayProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

/**
 * Paymongo adapter responsible for processing payment failure webhook events.
 */
public class PaymongoPaymentFailedAdapter implements WebhookEventHandler {

    private static final Logger log = LoggerFactory.getLogger(PaymongoPaymentFailedAdapter.class);
    private final PaymentFailureUseCase paymentFailureUseCase;
    private final ObjectMapper objectMapper;

    /**
     * Constructs a new {@link PaymongoPaymentFailedAdapter}.
     *
     * @param paymentFailureUseCase use case for processing failed payment transactions
     * @param objectMapper          objectMapper instance for JSON deserialization
     */
    public PaymongoPaymentFailedAdapter(PaymentFailureUseCase paymentFailureUseCase, ObjectMapper objectMapper) {
        this.paymentFailureUseCase = paymentFailureUseCase;
        this.objectMapper = objectMapper;
    }

    /** {@inheritDoc} */
    @Override
    public String provider() {
        return PaymentGatewayProvider.PAYMONGO.getValue();
    }

    /** {@inheritDoc} */
    @Override
    public String eventType() {
        return PaymongoEventTypes.PAYMENT_FAILED;
    }

    /**
     * Deserializes the Paymongo webhook payload into a {@link PaymongoEventPayload} object and triggers
     * the {@link PaymentFailureService}.
     *
     * @param webhook the persisted webhook entity containing the raw event payload
     * @throws RuntimeException if JSON parsing fails
     */
    @Override
    public void handle(PaymentGatewayWebhook webhook) {
        log.info("Parsing {} for event: {}", PaymongoEventTypes.PAYMENT_FAILED, webhook.getEventId());
        try {
            PaymongoEventPayload eventPayload = objectMapper.readValue(webhook.getPayload(), PaymongoEventPayload.class);
            PaymentFailureCommand command = new PaymentFailureCommand(eventPayload.data().id());
            paymentFailureUseCase.handleFailure(command);
        } catch (JacksonException e) {
            throw new RuntimeException(e);
        }
    }
}
