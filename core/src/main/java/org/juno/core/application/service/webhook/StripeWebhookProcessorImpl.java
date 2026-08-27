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

import org.juno.core.application.command.webhook.IngestWebhookCommand;
import org.juno.core.application.port.in.webhook.StripeWebhookUseCase;
import org.juno.core.application.port.out.webhook.WebhookEventHandler;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.event.webhook.PaymentWebhookReceivedEvent;
import org.juno.core.domain.port.repository.webhook.WebhookRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Application Service responsible for ingesting pre-validated Stripe webhooks and managing
 * their asynchronous execution lifecycle.
 */
@Service
public class StripeWebhookProcessorImpl extends AbstractPaymentWebhookProcessor implements StripeWebhookUseCase {

    private final ApplicationEventPublisher eventPublisher;

    /**
     * Constructs a new instance of {@link StripeWebhookProcessorImpl}.
     *
     * @param webhookRepository repository interface for persisting webhook audit logs
     * @param handlers          map of registered outbound webhook event handlers
     * @param eventPublisher    publisher for emitting internal domain events
     */
    public StripeWebhookProcessorImpl(
            WebhookRepository webhookRepository,
            Map<String, WebhookEventHandler> handlers,
            ApplicationEventPublisher eventPublisher)
    {
        super(webhookRepository, handlers);
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    @Override
    public PaymentGatewayWebhook receiveEvent(IngestWebhookCommand command) {
        Optional<PaymentGatewayWebhook> existing = findExistingWebhook(
                command.provider(),
                command.eventId()
        );
        if (existing.isPresent()) {
            return existing.get();
        }

        PaymentGatewayWebhook webhook = PaymentGatewayWebhook.builder()
                .provider(command.provider())
                .eventId(command.eventId())
                .eventType(command.eventType())
                .payload(command.rawPayload())
                .receivedAt(Instant.now())
                .processed(false)
                .build();

        PaymentGatewayWebhook savedWebhook = webhookRepository.save(webhook);
        eventPublisher.publishEvent(new PaymentWebhookReceivedEvent(savedWebhook.getId()));
        return savedWebhook;
    }

    // @Async runs this method on a separate worker thread pool.
    // @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT) ensures this code
    // only runs AFTER the database transaction in receiveEvent() has safely finished writing and committing.
    /**
     * Asynchronously handles {@link PaymentWebhookReceivedEvent} on a worker thread after the database transaction commits.
     *
     * @param event the internal webhook received event containing the stored webhook ID
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPaymentWebhookReceived(PaymentWebhookReceivedEvent event) {
        processEvent(event.webhookId());
    }

    @Override
    public void processEvent(UUID webhookId) {
        super.processEvent(webhookId);
    }
}