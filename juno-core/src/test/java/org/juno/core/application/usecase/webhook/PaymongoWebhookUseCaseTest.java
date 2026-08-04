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

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.event.webhook.PaymentWebhookReceivedEvent;
import org.juno.core.domain.exception.webhook.WebhookSignatureException;
import org.juno.core.domain.port.webhook.WebhookRepository;
import org.juno.core.domain.service.webhook.WebhookEventHandler;
import org.juno.core.infrastructure.gateway.paymongo.mapper.PaymongoWebhookMapper;
import org.juno.core.infrastructure.util.security.PaymongoSignatureVerifier;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PaymongoWebhookUseCaseTest {

    @Mock
    private WebhookRepository webhookRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private PaymongoSignatureVerifier paymongoSignatureVerifier;

    @Mock
    private PaymongoWebhookMapper webhookMapper;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private WebhookEventHandler webhookEventHandler;

    private Map<String, WebhookEventHandler> handlers;
    private PaymongoWebhookUseCase paymongoWebhookUseCase;

    private static final String SECRET = "whsec_test_paymongo_secret";

    @BeforeEach
    void setUp() {
        handlers = new HashMap<>();
        paymongoWebhookUseCase = new PaymongoWebhookUseCase(
                webhookRepository,
                eventPublisher,
                paymongoSignatureVerifier,
                webhookMapper,
                objectMapper,
                handlers,
                SECRET
        );
    }

    @Test
    @DisplayName("receiveEvent should throw WebhookSignatureException when signature verification fails")
    void receiveEvent_InvalidSignature_ThrowsException() {
        String payload = "{\"data\":{\"id\":\"evt_123\",\"attributes\":{\"type\":\"source.chargeable\"}}}";
        String invalidSignature = "t=123,te=invalid,li=invalid";

        given(paymongoSignatureVerifier.isValidSignature(payload, invalidSignature, SECRET)).willReturn(false);

        assertThatThrownBy(() -> paymongoWebhookUseCase.receiveEvent(payload, invalidSignature))
                .isInstanceOf(WebhookSignatureException.class);
    }

    @Test
    @DisplayName("onPaymentWebhookReceived should trigger async handler execution via event listener")
    void onPaymentWebhookReceived_ValidEvent_ProcessesSuccessfully() {
        UUID webhookId = UUID.randomUUID();
        PaymentGatewayWebhook webhook = PaymentGatewayWebhook.builder()
                .id(webhookId)
                .provider("PAYMONGO")
                .eventId("evt_123")
                .eventType("source.chargeable")
                .payload("{}")
                .receivedAt(Instant.now())
                .processed(false)
                .build();

        handlers.put("PAYMONGO:source.chargeable", webhookEventHandler);

        given(webhookRepository.findById(webhookId)).willReturn(Optional.of(webhook));
        given(webhookRepository.save(any(PaymentGatewayWebhook.class))).willAnswer(invocation -> invocation.getArgument(0));

        paymongoWebhookUseCase.onPaymentWebhookReceived(new PaymentWebhookReceivedEvent(webhookId));

        verify(webhookEventHandler, times(1)).handle(webhook);
        assertThat(webhook.isProcessed()).isTrue();
        assertThat(webhook.getProcessedAt()).isNotNull();
        verify(webhookRepository, times(1)).save(webhook);
    }
}