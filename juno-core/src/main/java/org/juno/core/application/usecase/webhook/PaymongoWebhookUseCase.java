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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.event.webhook.PaymentWebhookReceivedEvent;
import org.juno.core.domain.exception.webhook.WebhookSignatureException;
import org.juno.core.domain.port.webhook.WebhookRepository;
import org.juno.core.domain.service.webhook.PaymongoWebhookService;
import org.juno.core.domain.service.webhook.WebhookEventHandler;
import org.juno.core.infrastructure.gateway.paymongo.dto.PaymongoEventPayload;
import org.juno.core.infrastructure.gateway.paymongo.mapper.PaymongoWebhookMapper;
import org.juno.core.infrastructure.gateway.shared.PaymentGatewayProvider;
import org.juno.core.infrastructure.util.security.PaymongoSignatureVerifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Application Use Case responsible for receiving and processing Paymongo webhook events.
 * <p>
 * This service implements the {@link PaymongoWebhookService} contract and manages the complete lifecycle of
 * asynchronous webhook notifications received from Paymongo.
 * </p>
 */
@Service
public class PaymongoWebhookUseCase extends AbstractPaymentWebhookUseCase implements PaymongoWebhookService {

    private final ApplicationEventPublisher eventPublisher;
    private final PaymongoSignatureVerifier paymongoSignatureVerifier;
    private final PaymongoWebhookMapper webhookMapper;
    private final ObjectMapper objectMapper;
    private final String secret;

    /**
     * Constructs a new instance of {@link PaymongoWebhookUseCase}.
     *
     * @param webhookRepository          repository interface for persisting webhook audit logs
     * @param eventPublisher             publisher for emitting internal domain events
     * @param paymongoSignatureVerifier  utility for HMAC signature verification
     * @param webhookMapper              mapper for converting Paymongo DTOs to entity models
     * @param objectMapper               Jackson JSON object mapper instance
     * @param eventHandlerMap            map of registered webhook event handlers keyed by provider:eventType
     * @param secret                     Paymongo webhook signing secret configured for verification
     */
    public PaymongoWebhookUseCase(
            WebhookRepository webhookRepository, ApplicationEventPublisher eventPublisher,
            PaymongoSignatureVerifier paymongoSignatureVerifier,
            PaymongoWebhookMapper webhookMapper,
            ObjectMapper objectMapper,
            Map<String, WebhookEventHandler> eventHandlerMap,
            @Value("${paymongo.webhook-secret}") String secret) {
        super(webhookRepository, eventHandlerMap);
        this.eventPublisher = eventPublisher;
        this.paymongoSignatureVerifier = paymongoSignatureVerifier;
        this.webhookMapper = webhookMapper;
        this.objectMapper = objectMapper;
        this.secret = secret;
    }

    /**
     * Receives and validates an incoming Paymongo webhook payload before persisting it.
     * <pre>
     * Execution Steps:
     * 1. Validate 'signatureHeader' and 'rawPayload' presence
     * 2. Verify HMAC signature and timestamp age via PaymongoSignatureVerifier
     * 3. Deserialize raw JSON payload into PaymongoEventPayload DTO
     * 4. Check repository for duplicate event ID (Idempotency)
     * 5. Map payload to PaymentGatewayWebhook entity and persist
     * 6. Emit PaymentWebhookReceivedEvent for async processing
     * </pre>
     *
     * @param rawPayload the unparsed HTTP request body string
     * @param signatureHeader the Paymongo-Signature header value
     * @return the existing {@link PaymentGatewayWebhook} if already present, or the newly saved entity
     * @throws WebhookSignatureException if signature is missing, invalid, or expired
     */
    @Transactional
    @Override
    public PaymentGatewayWebhook receiveEvent(String rawPayload, String signatureHeader) {
        if (signatureHeader == null || signatureHeader.isBlank() || rawPayload == null || rawPayload.isBlank()) {
            throw new WebhookSignatureException();
        }

        if (!paymongoSignatureVerifier.isValidSignature(rawPayload, signatureHeader, secret)) {
            throw new WebhookSignatureException();
        }

        PaymongoEventPayload mappedPayload;
        try {
            mappedPayload = objectMapper.readValue(rawPayload, PaymongoEventPayload.class);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse Paymongo webhook payload", e);
            throw new IllegalStateException("Failed to process payload", e);
        }

        Optional<PaymentGatewayWebhook> existing = findExistingWebhook(
                PaymentGatewayProvider.PAYMONGO.getValue(),
                mappedPayload.data().id()
        );
        if (existing.isPresent()) {
            return existing.get();
        }

        PaymentGatewayWebhook webhook = webhookMapper.toEntity(mappedPayload, rawPayload);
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

    /** {@inheritDoc} */
    @Override
    public void processEvent(UUID webhookId) {
        super.processEvent(webhookId);
    }
}