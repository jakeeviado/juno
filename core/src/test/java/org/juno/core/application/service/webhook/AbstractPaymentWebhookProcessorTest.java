/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.webhook;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.juno.core.application.port.out.webhook.WebhookEventHandler;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.port.repository.webhook.WebhookRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractPaymentWebhookProcessorTest {

  @Mock private WebhookRepository webhookRepository;

  @Mock private WebhookEventHandler webhookEventHandler;

  private Map<String, WebhookEventHandler> handlers;
  private TestPaymentWebhookProcessor useCase;

  private static class TestPaymentWebhookProcessor extends AbstractPaymentWebhookProcessor {
    public TestPaymentWebhookProcessor(
        WebhookRepository webhookRepository, Map<String, WebhookEventHandler> handlers) {
      super(webhookRepository, handlers);
    }
  }

  @BeforeEach
  void setUp() {
    handlers = new HashMap<>();
    useCase = new TestPaymentWebhookProcessor(webhookRepository, handlers);
  }

  @Test
  @DisplayName("processEvent should skip processing if webhook is already marked as processed")
  void processEvent_AlreadyProcessed_SkipsExecution() {
    UUID webhookId = UUID.randomUUID();
    PaymentGatewayWebhook webhook =
        PaymentGatewayWebhook.builder().id(webhookId).processed(true).build();

    given(webhookRepository.findById(webhookId)).willReturn(Optional.of(webhook));

    useCase.processEvent(webhookId);

    verify(webhookRepository, never()).save(any());
  }

  @Test
  @DisplayName("processEvent should execute matching handler and mark webhook as processed")
  void processEvent_ValidHandler_ProcessesSuccessfully() {
    UUID webhookId = UUID.randomUUID();
    PaymentGatewayWebhook webhook =
        PaymentGatewayWebhook.builder()
            .id(webhookId)
            .provider("STRIPE")
            .eventType("charge.refunded")
            .processed(false)
            .build();

    handlers.put("STRIPE:charge.refunded", webhookEventHandler);

    given(webhookRepository.findById(webhookId)).willReturn(Optional.of(webhook));
    given(webhookRepository.save(any(PaymentGatewayWebhook.class)))
        .willAnswer(invocation -> invocation.getArgument(0));

    useCase.processEvent(webhookId);

    verify(webhookEventHandler, times(1)).handle(webhook);
    assertThat(webhook.isProcessed()).isTrue();
    assertThat(webhook.getProcessedAt()).isNotNull();
    verify(webhookRepository, times(1)).save(webhook);
  }

  @Test
  @DisplayName("processEvent should record failure reason when no handler is registered")
  void processEvent_NoMatchingHandler_RecordsFailure() {
    UUID webhookId = UUID.randomUUID();
    PaymentGatewayWebhook webhook =
        PaymentGatewayWebhook.builder()
            .id(webhookId)
            .provider("STRIPE")
            .eventType("unregistered.event")
            .processed(false)
            .build();

    given(webhookRepository.findById(webhookId)).willReturn(Optional.of(webhook));
    given(webhookRepository.save(any(PaymentGatewayWebhook.class)))
        .willAnswer(invocation -> invocation.getArgument(0));

    useCase.processEvent(webhookId);

    assertThat(webhook.isProcessed()).isFalse();
    assertThat(webhook.getFailureReason())
        .contains("No handler registered for lookup key: STRIPE:unregistered.event");
    verify(webhookRepository, times(1)).save(webhook);
  }

  @Test
  @DisplayName("processEvent should capture exception message when handler throws an error")
  void processEvent_HandlerThrowsException_RecordsFailureReason() {
    UUID webhookId = UUID.randomUUID();
    PaymentGatewayWebhook webhook =
        PaymentGatewayWebhook.builder()
            .id(webhookId)
            .provider("STRIPE")
            .eventType("charge.refunded")
            .processed(false)
            .build();

    handlers.put("STRIPE:charge.refunded", webhookEventHandler);
    doThrow(new RuntimeException("Database timeout")).when(webhookEventHandler).handle(webhook);

    given(webhookRepository.findById(webhookId)).willReturn(Optional.of(webhook));
    given(webhookRepository.save(any(PaymentGatewayWebhook.class)))
        .willAnswer(invocation -> invocation.getArgument(0));

    useCase.processEvent(webhookId);

    assertThat(webhook.isProcessed()).isFalse();
    assertThat(webhook.getFailureReason()).isEqualTo("Database timeout");
    verify(webhookRepository, times(1)).save(webhook);
  }

  @Test
  @DisplayName("processEvent should throw EntityNotFoundException when webhook ID is missing")
  void processEvent_WebhookNotFound_ThrowsException() {
    UUID webhookId = UUID.randomUUID();
    given(webhookRepository.findById(webhookId)).willReturn(Optional.empty());

    assertThatThrownBy(() -> useCase.processEvent(webhookId))
        .isInstanceOf(EntityNotFoundException.class);
  }
}
