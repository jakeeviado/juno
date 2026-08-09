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
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.event.webhook.PaymentWebhookReceivedEvent;
import org.juno.core.domain.exception.webhook.WebhookSignatureException;
import org.juno.core.domain.port.repository.webhook.WebhookRepository;
import org.juno.core.application.port.in.webhook.PaymongoWebhookUseCase;
import org.juno.core.application.port.out.webhook.WebhookEventHandler;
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
 * Application Use Case responsible for receiving and processing Paymongo webhook events.
 * <p>
 * This service implements the {@link PaymongoWebhookUseCase} contract and manages the complete lifecycle of
 * asynchronous webhook notifications received from Paymongo.
 * </p>
 */
@Service
public class PaymongoWebhookProcessorImpl extends AbstractPaymentWebhookProcessor implements PaymongoWebhookUseCase {

    private final WebhookRepository webhookRepository;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Constructs a new instance of {@link PaymongoWebhookProcessorImpl}.
     *
     * @param webhookRepository  repository interface for persisting webhook audit logs
     * @param eventPublisher     publisher for emitting internal domain events
     * @param eventHandlerMap    map of registered webhook event handlers keyed by provider:eventType
     */
    public PaymongoWebhookProcessorImpl(
            WebhookRepository webhookRepository,
            ApplicationEventPublisher eventPublisher,
            Map<String, WebhookEventHandler> eventHandlerMap)
    {
        super(webhookRepository, eventHandlerMap);
        this.eventPublisher = eventPublisher;
        this.webhookRepository = webhookRepository;
    }

    @Transactional
    @Override
    public PaymentGatewayWebhook receiveEvent(IngestWebhookCommand command) {
        Optional<PaymentGatewayWebhook> existing = findExistingWebhook(command.provider(), command.eventId());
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

    @Override
    public void processEvent(UUID webhookId) {
        super.processEvent(webhookId);
    }
}