package org.juno.core.infrastructure.gateway.stripe.handler;

import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import org.juno.core.application.command.webhook.ProcessPaymentSuccessCommand;
import org.juno.core.application.usecase.webhook.ProcessPaymentSuccessUseCase;
import org.juno.core.domain.constant.StripeEventTypes;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.service.webhook.StripeEventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/**
 * Stripe adapter for handling successful payment intent events.
 */
@Component
public class StripePaymentIntentSucceededAdapter implements StripeEventHandler {

    private static final Logger log = LoggerFactory.getLogger(StripePaymentIntentSucceededAdapter.class);
    private final ProcessPaymentSuccessUseCase processPaymentSuccessUseCase;

    public StripePaymentIntentSucceededAdapter(ProcessPaymentSuccessUseCase processPaymentSuccessUseCase) {
        this.processPaymentSuccessUseCase = processPaymentSuccessUseCase;
    }

    @Override
    public String eventType() {
        return StripeEventTypes.PAYMENT_INTENT_SUCCEEDED;
    }

    @Override
    public void handle(PaymentGatewayWebhook webhook) throws EventDataObjectDeserializationException {
        log.info("Parsing {} for event: {}", StripeEventTypes.PAYMENT_INTENT_SUCCEEDED, webhook.getEventId());

        ObjectMapper mapper = new ObjectMapper();
        Event event = mapper.readValue(webhook.getPayload(), Event.class);
        PaymentIntent paymentIntent = (PaymentIntent) event.getDataObjectDeserializer().deserializeUnsafe();

        ProcessPaymentSuccessCommand command = new ProcessPaymentSuccessCommand(paymentIntent.getId());

        processPaymentSuccessUseCase.execute(command);
    }
}