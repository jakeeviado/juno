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
package org.juno.core.application.port.out.webhook;

import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;

/**
 * Domain Service Contract for processing individual webhook event types.
 * <p>
 * Each implementation encapsulates the domain rules and state transitions required for a specific
 * notification type received from the payment gateway.
 * </p>
 */
public interface WebhookEventHandler {

    /**
     * Identifies the payment gateway provider supported by this handler.
     *
     * @return the provider identifier string (e.g., {@code stripe}, {@code paymongo})
     */
    String provider();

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
     */
    void handle(PaymentGatewayWebhook webhook);
}
