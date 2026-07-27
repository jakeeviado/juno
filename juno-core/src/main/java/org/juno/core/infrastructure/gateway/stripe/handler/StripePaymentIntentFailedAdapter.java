package org.juno.core.infrastructure.gateway.stripe.handler;

import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import org.juno.core.application.command.webhook.ProcessPaymentFailureCommand;
import org.juno.core.application.usecase.webhook.ProcessPaymentFailureUseCase;
import org.juno.core.domain.constant.StripeEventTypes;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.service.webhook.StripeEventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/**
 * Stripe adapter for handling payment intent failure events.
 */
@Component
public class StripePaymentIntentFailedAdapter implements StripeEventHandler {

    private static final Logger log = LoggerFactory.getLogger(StripePaymentIntentFailedAdapter.class);
    private final ProcessPaymentFailureUseCase processPaymentFailureUseCase;

    public StripePaymentIntentFailedAdapter(ProcessPaymentFailureUseCase processPaymentFailureUseCase) {
        this.processPaymentFailureUseCase = processPaymentFailureUseCase;
    }

    @Override
    public String eventType() {
        return StripeEventTypes.PAYMENT_INTENT_PAYMENT_FAILED;
    }

    @Override
    public void handle(PaymentGatewayWebhook webhook) throws EventDataObjectDeserializationException {
        log.info("Parsing {} for event: {}", StripeEventTypes.PAYMENT_INTENT_PAYMENT_FAILED, webhook.getEventId());

        ObjectMapper mapper = new ObjectMapper();
        Event event = mapper.readValue(webhook.getPayload(), Event.class);
        PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer().deserializeUnsafe();

        ProcessPaymentFailureCommand command = new ProcessPaymentFailureCommand(paymentIntent.getId());

        processPaymentFailureUseCase.execute(command);
    }
}