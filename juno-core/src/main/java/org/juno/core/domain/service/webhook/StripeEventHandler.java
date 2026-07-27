/*
 * Juno Core - Payment & Wallet Engine
 * Copyright (C) 2026 Jake Viado (oomkilled)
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
package org.juno.core.domain.service.webhook;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.stripe.exception.EventDataObjectDeserializationException;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;

/**
 * Domain Service Contract for processing individual Stripe webhook event types.
 * <p>
 * Each implementation encapsulates the domain rules and state transitions required for a specific
 * notification type received from the payment gateway.
 * </p>
 *
 * @see StripeWebhookService
 * @see <a href="https://stripe.com/docs/api/events/types">Stripe Event Types Documentation</a>
 */
public interface StripeEventHandler {

    /**
     * Identifies the specific Stripe event type supported by this handler.
     *
     * @return the unique event type string (e.g., {@code payment_intent.succeeded})
     */
    String eventType();

    /**
     * Executes the business rules for the given webhook event.
     *
     * @param webhook the persisted webhook record containing the raw event payload
     * @throws EventDataObjectDeserializationException if the gateway data object fails to deserialize
     * @throws JsonProcessingException if a JSON parsing error occurs while reading the payload
     */
    void handle(PaymentGatewayWebhook webhook) throws EventDataObjectDeserializationException, JsonProcessingException;
}
