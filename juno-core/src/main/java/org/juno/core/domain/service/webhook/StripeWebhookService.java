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

import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;

import java.util.UUID;

/**
 * Domain Service Contract for receiving, validating, and asynchronously processing Stripe webhooks.
 *
 * @see <a href="https://stripe.com/docs/webhooks">Stripe Webhooks Overview</a>
 */
public interface StripeWebhookService {

    /**
     * Receives, validates, and persistently ingests an incoming Stripe webhook event idempotently.
     * <p>
     * - Constructs and validates the event payload using the signature and secret.<br>
     * - Checks for duplicate events and persists the raw webhook record to the database.<br>
     * - Publishes an internal event for asynchronous execution *only after* the transaction commits.
     * </p>
     *
     * @param payload raw JSON payload string from Stripe
     * @param signatureHeader value of the Stripe-Signature HTTP header
     * @return the persisted {@link PaymentGatewayWebhook} entity
     * @see <a href="https://stripe.com/docs/api/events/object">Stripe Event Object</a>
     */
    PaymentGatewayWebhook receiveEvent(String payload, String signatureHeader);

    /**
     * Processes a stored webhook event asynchronously by its unique identifier in a separate transaction.
     * <p>
     * - Fetches the persisted webhook entity from the database.<br>
     * - Dispatches the event to the appropriate registered handler based on the event type.<br>
     * - Marks the webhook as successfully processed or records failure reasons securely.
     * </p>
     *
     * @param webhookId the unique identifier of the webhook to process
     */
    void processEvent(UUID webhookId);
}
