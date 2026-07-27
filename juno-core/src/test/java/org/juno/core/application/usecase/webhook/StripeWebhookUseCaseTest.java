package org.juno.core.application.usecase.webhook;

import com.stripe.net.Webhook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.event.webhook.StripeWebhookReceivedEvent;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.exception.webhook.WebhookSignatureException;
import org.juno.core.domain.port.webhook.WebhookRepository;
import org.juno.core.domain.service.webhook.StripeEventHandler;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StripeWebhookUseCaseTest {

    @Mock
    private WebhookRepository webhookRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private StripeEventHandler stripeEventHandler;

    private Map<String, StripeEventHandler> handlers;
    private StripeWebhookUseCase stripeWebhookUseCase;

    private static final String SECRET = "whsec_test_secret";

    @BeforeEach
    void setUp() {
        handlers = new HashMap<>();
        stripeWebhookUseCase = new StripeWebhookUseCase(webhookRepository, handlers, eventPublisher, SECRET);
    }

    @Test
    @DisplayName("receiveEvent should throw WebhookSignatureException when signature verification fails")
    void receiveEvent_InvalidSignature_ThrowsException() {
        String payload = "{\"id\":\"evt_123\",\"type\":\"payment_intent.succeeded\"}";
        String invalidSignature = "t=123,v1=invalid_signature";
        assertThatThrownBy(() -> stripeWebhookUseCase.receiveEvent(payload, invalidSignature))
                .isInstanceOf(WebhookSignatureException.class);
    }

    @Test
    @DisplayName("processEvent should successfully execute registered handler and mark webhook as processed")
    void processEvent_ValidHandler_ProcessesSuccessfully() throws Exception {
        UUID webhookId = UUID.randomUUID();
        PaymentGatewayWebhook webhook = PaymentGatewayWebhook.builder()
                .id(webhookId)
                .provider("stripe")
                .eventId("evt_123")
                .eventType("payment_intent.succeeded")
                .payload("{}")
                .receivedAt(Instant.now())
                .processed(false)
                .build();

        handlers.put("payment_intent.succeeded", stripeEventHandler);

        given(webhookRepository.findById(webhookId)).willReturn(Optional.of(webhook));
        given(webhookRepository.save(any(PaymentGatewayWebhook.class))).willAnswer(invocation -> invocation.getArgument(0));

        stripeWebhookUseCase.processEvent(webhookId);

        verify(stripeEventHandler, times(1)).handle(webhook);
        assertThat(webhook.isProcessed()).isTrue();
        assertThat(webhook.getProcessedAt()).isNotNull();
        verify(webhookRepository, times(1)).save(webhook);
    }

    @Test
    @DisplayName("processEvent should handle unhandled event types gracefully and record failure reason")
    void processEvent_UnhandledEventType_RecordsFailure() {
        UUID webhookId = UUID.randomUUID();
        PaymentGatewayWebhook webhook = PaymentGatewayWebhook.builder()
                .id(webhookId)
                .provider("stripe")
                .eventId("evt_999")
                .eventType("unknown.event")
                .payload("{}")
                .receivedAt(Instant.now())
                .processed(false)
                .build();

        given(webhookRepository.findById(webhookId)).willReturn(Optional.of(webhook));
        given(webhookRepository.save(any(PaymentGatewayWebhook.class))).willAnswer(invocation -> invocation.getArgument(0));

        stripeWebhookUseCase.processEvent(webhookId);

        assertThat(webhook.isProcessed()).isFalse();
        assertThat(webhook.getFailureReason()).contains("No handler registered for event type");
        verify(webhookRepository, times(1)).save(webhook);
    }

    @Test
    @DisplayName("processEvent should throw EntityNotFoundException when webhook ID does not exist")
    void processEvent_NotFound_ThrowsException() {
        UUID webhookId = UUID.randomUUID();
        given(webhookRepository.findById(webhookId)).willReturn(Optional.empty());

        assertThatThrownBy(() -> stripeWebhookUseCase.processEvent(webhookId))
                .isInstanceOf(EntityNotFoundException.class);
    }
}