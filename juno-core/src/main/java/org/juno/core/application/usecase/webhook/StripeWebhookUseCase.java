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
package org.juno.core.application.usecase.webhook;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.net.Webhook;
import jakarta.transaction.Transactional;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.event.webhook.StripeWebhookReceivedEvent;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.exception.webhook.WebhookSignatureException;
import org.juno.core.domain.port.webhook.WebhookRepository;
import org.juno.core.domain.service.webhook.StripeEventHandler;
import org.juno.core.domain.service.webhook.StripeWebhookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Application Use Case responsible for receiving and processing Stripe webhook events.
 * <p>
 * This service implements the {@link StripeWebhookService} contract and manages the complete lifecycle of
 * asynchronous webhook notifications received from Stripe
 */
@Service
public class StripeWebhookUseCase implements StripeWebhookService {

    private static final Logger log = LoggerFactory.getLogger(StripeWebhookUseCase.class);
    private static final String PROVIDER = "stripe";
    private final WebhookRepository webhookRepository;
    private final Map<String, StripeEventHandler> handlers;

    // event publisher used to trigger asynchronous
    // processing internally (in-memory event bus pattern)
    private final ApplicationEventPublisher eventPublisher;

    @Value("${stripe.webhook-secret}") String secret;

    public StripeWebhookUseCase(
            WebhookRepository webhookRepository,
            Map<String, StripeEventHandler> handlers, ApplicationEventPublisher eventPublisher,
            @Value("${stripe.webhook-secret}") String secret)
    {
        this.webhookRepository = webhookRepository;
        this.handlers = handlers;
        this.eventPublisher = eventPublisher;
        this.secret = secret;
    }

    @Transactional
    @Override
    public PaymentGatewayWebhook receiveEvent(String payload, String signatureHeader)
    {
        Event event;
        try {
            event = Webhook.constructEvent(payload, signatureHeader, secret);
        } catch (SignatureVerificationException e) {
            throw new WebhookSignatureException(e);
        }

        Optional<PaymentGatewayWebhook> existing = webhookRepository.findByProviderAndEventId(PROVIDER, event.getId());
        if (existing.isPresent()) {
            log.info("Duplicate Stripe event {} received, returning existing record", event.getId());
            return existing.get();
        }

        PaymentGatewayWebhook webhook = PaymentGatewayWebhook.builder()
                .provider(PROVIDER)
                .eventId(event.getId())
                .eventType(event.getType())
                .payload(payload)
                .receivedAt(Instant.now())
                .processed(false)
                .build();

        PaymentGatewayWebhook savedWebhook = webhookRepository.save(webhook);

        // publish event so processing happens asynchronously *after*
        // the database transaction commits successfully
        eventPublisher.publishEvent(new StripeWebhookReceivedEvent(savedWebhook.getId()));

        return savedWebhook;
    }

    // @Async runs this method on a separate worker thread pool.
    // @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT) ensures this code
    // only runs AFTER the database transaction in receiveEvent() has safely finished writing and committing.
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Override
    public void processEvent(UUID webhookId)
    {
        PaymentGatewayWebhook webhook = webhookRepository.findById(webhookId).orElseThrow(EntityNotFoundException::new);

        if (webhook.isProcessed()) {
            log.info("Webhook {} already processed — skipping", webhookId);
            return;
        }

        try {
            StripeEventHandler handler = handlers.get(webhook.getEventType());
            if (handler != null) {
                handler.handle(webhook);
                webhook.setProcessed(true);
                webhook.setProcessedAt(Instant.now());
            } else {
                log.warn("Unhandled Stripe event type: {}", webhook.getEventType());
                webhook.setFailureReason("No handler registered for event type: " + webhook.getEventType());
                webhook.setProcessed(false);
            }
        } catch (Exception e) {
            log.error("Failed processing webhook {}: {}", webhookId, e.getMessage(), e);
            webhook.setFailureReason(e.getMessage());
        } finally {
            webhookRepository.save(webhook);
        }
    }
}