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
package org.juno.core.domain.service.webhook;

import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;

import java.util.UUID;

/**
 * Domain Service Contract for receiving and processing Paymongo webhook notifications.
 */
public interface PaymongoWebhookService {

    /**
     * Receives, validates signature, and persists an incoming Paymongo webhook event payload.
     *
     * @param payload the raw JSON payload string from the HTTP request body
     * @param signatureHeader the {@code Paymongo-Signature} header value used for HMAC verification
     * @return the existing {@link PaymentGatewayWebhook} if already recorded, or the newly persisted entity
     */
    PaymentGatewayWebhook receiveEvent(String payload, String signatureHeader);

    /**
     * Asynchronously executes the event-handler pipeline for a persisted Paymongo webhook.
     *
     * @param webhookId the unique identifier of the webhook entity to process
     */
    void processEvent(UUID webhookId);
}
