package org.juno.core.infrastructure.gateway.stripe.handler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentMethod;
import org.juno.core.application.command.webhook.ProcessPaymentMethodAttachedCommand;
import org.juno.core.application.usecase.webhook.ProcessPaymentMethodAttachedUseCase;
import org.juno.core.domain.constant.StripeEventTypes;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.service.webhook.StripeEventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Stripe adapter for handling payment method attachment events.
 */
@Component
public class StripePaymentMethodAttachedAdapter implements StripeEventHandler {

    private static final Logger log = LoggerFactory.getLogger(StripePaymentMethodAttachedAdapter.class);
    private final ProcessPaymentMethodAttachedUseCase processPaymentMethodAttachedUseCase;

    public StripePaymentMethodAttachedAdapter(ProcessPaymentMethodAttachedUseCase processPaymentMethodAttachedUseCase) {
        this.processPaymentMethodAttachedUseCase = processPaymentMethodAttachedUseCase;
    }

    @Override
    public String eventType() {
        return StripeEventTypes.PAYMENT_METHOD_ATTACHED;
    }

    @Override
    public void handle(PaymentGatewayWebhook webhook) throws EventDataObjectDeserializationException, JsonProcessingException {
        log.info("Parsing {} for event: {}", StripeEventTypes.PAYMENT_METHOD_ATTACHED, webhook.getEventId());

        ObjectMapper mapper = new ObjectMapper();
        Event event = mapper.readValue(webhook.getPayload(), Event.class);
        PaymentMethod paymentMethod = (PaymentMethod) event.getDataObjectDeserializer().deserializeUnsafe();

        String brand = paymentMethod.getCard() != null ? paymentMethod.getCard().getBrand() : "n/a";
        String last4 = paymentMethod.getCard() != null ? paymentMethod.getCard().getLast4() : "n/a";

        ProcessPaymentMethodAttachedCommand command = new ProcessPaymentMethodAttachedCommand(
                paymentMethod.getId(),
                paymentMethod.getCustomer(),
                brand,
                last4
        );

        processPaymentMethodAttachedUseCase.execute(command);
    }
}