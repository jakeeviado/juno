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
package org.juno.core.application.usecase.webhook;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.net.Webhook;
import jakarta.transaction.Transactional;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.event.webhook.PaymentWebhookReceivedEvent;
import org.juno.core.domain.exception.webhook.WebhookSignatureException;
import org.juno.core.domain.port.webhook.WebhookRepository;
import org.juno.core.domain.service.webhook.WebhookEventHandler;
import org.juno.core.domain.service.webhook.StripeWebhookService;
import org.juno.core.infrastructure.gateway.shared.PaymentGatewayProvider;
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
public class StripeWebhookUseCase extends AbstractPaymentWebhookUseCase implements StripeWebhookService {

    private final ApplicationEventPublisher eventPublisher;
    private final String secret;

    /**
     * Constructs a new instance of {@link StripeWebhookUseCase}.
     *
     * @param webhookRepository  repository interface for persisting webhook audit logs
     * @param handlers           map of registered webhook event handlers keyed by provider:eventType
     * @param eventPublisher     publisher for emitting internal domain events
     * @param secret             Stripe webhook signing secret configured for verification
     */
    public StripeWebhookUseCase(
            WebhookRepository webhookRepository,
            Map<String, WebhookEventHandler> handlers,
            ApplicationEventPublisher eventPublisher,
            @Value("${stripe.webhook-secret}") String secret) {
        super(webhookRepository, handlers);
        this.eventPublisher = eventPublisher;
        this.secret = secret;
    }

    /**
     * Receives, verifies signature, and persists an incoming Stripe webhook event payload.
     * <p>
     * Performs cryptographic verification against the Stripe signing secret and checks for idempotency
     * before persisting the raw audit log entity and publishing a {@link PaymentWebhookReceivedEvent}.
     * </p>
     *
     * @param payload the raw JSON payload string from the HTTP request body
     * @param signatureHeader the {@code Stripe-Signature} header value
     * @return the existing {@link PaymentGatewayWebhook} if already present, or the newly saved entity
     * @throws WebhookSignatureException if the signature header verification fails or is malformed
     */
    @Transactional
    @Override
    public PaymentGatewayWebhook receiveEvent(String payload, String signatureHeader) {
        Event event;
        try {
            event = Webhook.constructEvent(payload, signatureHeader, secret);
        } catch (SignatureVerificationException e) {
            throw new WebhookSignatureException(e);
        }

        Optional<PaymentGatewayWebhook> existing = findExistingWebhook(
                PaymentGatewayProvider.STRIPE.getValue(),
                event.getId()
        );
        if (existing.isPresent()) {
            return existing.get();
        }

        PaymentGatewayWebhook webhook = PaymentGatewayWebhook.builder()
                .provider(PaymentGatewayProvider.STRIPE.getValue())
                .eventId(event.getId())
                .eventType(event.getType())
                .payload(payload)
                .receivedAt(Instant.now())
                .processed(false)
                .build();

        PaymentGatewayWebhook savedWebhook = webhookRepository.save(webhook);

        // publish event so processing happens asynchronously *after*
        // the database transaction commits successfully
        eventPublisher.publishEvent(new PaymentWebhookReceivedEvent(savedWebhook.getId()));

        return savedWebhook;
    }

    // @Async runs this method on a separate worker thread pool.
    // @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT) ensures this code
    // only runs AFTER the database transaction in receiveEvent() has safely finished writing and committing.
    /**
     * Asynchronously handles {@link PaymentWebhookReceivedEvent} after the database transaction commits.
     *
     * @param event the internal webhook received event containing the stored webhook ID
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPaymentWebhookReceived(PaymentWebhookReceivedEvent event) {
        processEvent(event.webhookId());
    }

    /** {@inheritDoc} */
    @Override
    public void processEvent(UUID webhookId) {
        super.processEvent(webhookId);
    }
}