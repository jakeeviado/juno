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
package org.juno.core.application.service.webhook;

import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.port.repository.webhook.WebhookRepository;
import org.juno.core.application.port.out.webhook.WebhookEventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Abstract base use case providing common orchestration logic for receiving,
 * dispatching, and processing incoming payment gateway webhooks.
 * <p>
 * Handles idempotency checks, handler routing via a provider-event key,
 * outcome tracking, and persistence updates.
 * </p>
 */
public abstract class AbstractPaymentWebhookProcessor {

    protected final Logger log = LoggerFactory.getLogger(AbstractPaymentWebhookProcessor.class);
    protected final WebhookRepository webhookRepository;
    protected final Map<String, WebhookEventHandler> handlers;

    /**
     * Constructs a new {@link AbstractPaymentWebhookProcessor}.
     *
     * @param webhookRepository repository port for managing webhook persistence
     * @param handlers          map of registered handlers keyed by provider and event type
     */
    protected AbstractPaymentWebhookProcessor(WebhookRepository webhookRepository, Map<String, WebhookEventHandler> handlers) {
        this.webhookRepository = webhookRepository;
        this.handlers = handlers;
    }

    /**
     * Fetches a stored webhook by its unique identifier and dispatches it to the appropriate
     * {@link WebhookEventHandler} based on its provider and event type.
     * <p>
     * Updates the webhook status to processed upon success or records failure details if
     * an error occurs or no matching handler is registered.
     * </p>
     *
     * @param webhookId the unique identifier of the webhook to process
     * @throws EntityNotFoundException if no webhook is found matching the provided ID
     */
    public void processEvent(UUID webhookId) {
        PaymentGatewayWebhook webhook = webhookRepository.findById(webhookId).orElseThrow(EntityNotFoundException::new);

        if (webhook.isProcessed()) {
            log.info("Webhook {} already processed, skipping...", webhookId);
            return;
        }

        try {
            String lookupKey = webhook.getProvider() + ":" + webhook.getEventType();
            WebhookEventHandler handler = handlers.get(lookupKey);

            if (handler != null) {
                handler.handle(webhook);
                webhook.setProcessed(true);
                webhook.setProcessedAt(Instant.now());
            } else {
                log.warn("Unhandled webhook event: {}", lookupKey);
                webhook.setFailureReason("No handler registered for lookup key: " + lookupKey);
                webhook.setProcessed(false);
            }
        } catch (Exception e) {
            log.error("Failed processing webhook {}: {}", webhookId, e.getMessage(), e);
            webhook.setFailureReason(e.getMessage());
        } finally {
            webhookRepository.save(webhook);
        }
    }

    /**
     * Helper method to check if a webhook with the given provider and event ID has already been persisted.
     *
     * @param provider the payment gateway provider name (e.g., "STRIPE", "PAYMONGO")
     * @param eventId  the provider-native event identifier
     * @return an {@link Optional} containing the existing webhook if found, or empty otherwise
     */
    protected Optional<PaymentGatewayWebhook> findExistingWebhook(String provider, String eventId) {
        Optional<PaymentGatewayWebhook> existing = webhookRepository.findByProviderAndEventId(provider, eventId);
        if (existing.isPresent()) {
            log.info("Duplicate {} webhook event ignored for event ID: {}", provider, eventId);
        }
        return existing;
    }
}