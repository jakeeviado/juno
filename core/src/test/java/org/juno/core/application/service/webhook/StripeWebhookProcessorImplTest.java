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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.juno.core.application.command.webhook.IngestWebhookCommand;
import org.juno.core.application.port.out.webhook.WebhookEventHandler;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.event.webhook.PaymentWebhookReceivedEvent;
import org.juno.core.domain.port.repository.webhook.WebhookRepository;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class StripeWebhookProcessorImplTest {

    @Mock
    private WebhookRepository webhookRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private WebhookEventHandler webhookEventHandler;

    private Map<String, WebhookEventHandler> handlers;
    private StripeWebhookProcessorImpl stripeWebhookServiceImpl;

    @BeforeEach
    void setUp() {
        handlers = new HashMap<>();
        stripeWebhookServiceImpl = new StripeWebhookProcessorImpl(webhookRepository, handlers, eventPublisher);
    }

    @Test
    @DisplayName("receiveEvent should persist webhook and publish internal domain event when new")
    void receiveEvent_NewEvent_PersistsAndPublishesEvent() {
        IngestWebhookCommand command = new IngestWebhookCommand(
                "STRIPE",
                "evt_123",
                "payment_intent.succeeded",
                "{\"id\":\"evt_123\"}"
        );

        UUID generatedId = UUID.randomUUID();
        given(webhookRepository.findByProviderAndEventId("STRIPE", "evt_123"))
                .willReturn(Optional.empty());

        given(webhookRepository.save(any(PaymentGatewayWebhook.class))).willAnswer(invocation -> {
            PaymentGatewayWebhook entity = invocation.getArgument(0);
            entity.setId(generatedId);
            return entity;
        });

        PaymentGatewayWebhook result = stripeWebhookServiceImpl.receiveEvent(command);

        assertThat(result).isNotNull();
        assertThat(result.getProvider()).isEqualTo("STRIPE");
        assertThat(result.getEventId()).isEqualTo("evt_123");
        assertThat(result.getEventType()).isEqualTo("payment_intent.succeeded");

        ArgumentCaptor<PaymentWebhookReceivedEvent> eventCaptor = ArgumentCaptor.forClass(PaymentWebhookReceivedEvent.class);
        verify(eventPublisher, times(1)).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().webhookId()).isEqualTo(generatedId);
    }

    @Test
    @DisplayName("receiveEvent should return existing entity and skip publishing event if already processed")
    void receiveEvent_DuplicateEvent_ReturnsExistingWithoutPublishing() {
        IngestWebhookCommand command = new IngestWebhookCommand(
                "STRIPE",
                "evt_123",
                "payment_intent.succeeded",
                "{\"id\":\"evt_123\"}"
        );

        PaymentGatewayWebhook existingWebhook = PaymentGatewayWebhook.builder()
                .id(UUID.randomUUID())
                .provider("STRIPE")
                .eventId("evt_123")
                .eventType("payment_intent.succeeded")
                .payload("{\"id\":\"evt_123\"}")
                .receivedAt(Instant.now())
                .processed(true)
                .build();

        given(webhookRepository.findByProviderAndEventId("STRIPE", "evt_123"))
                .willReturn(Optional.of(existingWebhook));

        PaymentGatewayWebhook result = stripeWebhookServiceImpl.receiveEvent(command);

        assertThat(result).isEqualTo(existingWebhook);
        verify(webhookRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    @DisplayName("onPaymentWebhookReceived should trigger async handler execution via event listener")
    void onPaymentWebhookReceived_ValidEvent_ProcessesSuccessfully() {
        UUID webhookId = UUID.randomUUID();
        PaymentGatewayWebhook webhook = PaymentGatewayWebhook.builder()
                .id(webhookId)
                .provider("STRIPE")
                .eventId("evt_123")
                .eventType("payment_intent.succeeded")
                .payload("{}")
                .receivedAt(Instant.now())
                .processed(false)
                .build();

        handlers.put("STRIPE:payment_intent.succeeded", webhookEventHandler);

        given(webhookRepository.findById(webhookId)).willReturn(Optional.of(webhook));
        given(webhookRepository.save(any(PaymentGatewayWebhook.class))).willAnswer(invocation -> invocation.getArgument(0));

        stripeWebhookServiceImpl.onPaymentWebhookReceived(new PaymentWebhookReceivedEvent(webhookId));

        verify(webhookEventHandler, times(1)).handle(webhook);
        assertThat(webhook.isProcessed()).isTrue();
        assertThat(webhook.getProcessedAt()).isNotNull();
        verify(webhookRepository, times(1)).save(webhook);
    }
}