package org.juno.core.infrastructure.gateway.stripe.handler;

import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.model.Charge;
import com.stripe.model.Event;
import org.juno.core.application.command.webhook.ProcessRefundCommand;
import org.juno.core.application.usecase.webhook.ProcessRefundUseCase;
import org.juno.core.domain.constant.StripeEventTypes;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.service.webhook.StripeEventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class StripeChargeRefundAdapter implements StripeEventHandler {

    private static final Logger log = LoggerFactory.getLogger(StripeChargeRefundAdapter.class);
    private final ProcessRefundUseCase processRefundUseCase;

    public StripeChargeRefundAdapter(ProcessRefundUseCase processRefundUseCase) {
        this.processRefundUseCase = processRefundUseCase;
    }

    @Override
    public String eventType() {
        return StripeEventTypes.CHARGE_REFUNDED;
    }

    @Override
    public void handle(PaymentGatewayWebhook webhook) throws EventDataObjectDeserializationException {
        log.info("Parsing {} for event: {}", StripeEventTypes.CHARGE_REFUNDED, webhook.getEventId());

        ObjectMapper mapper = new ObjectMapper();
        Event event = mapper.readValue(webhook.getPayload(), Event.class);
        Charge charge = (Charge) event.getDataObjectDeserializer().deserializeUnsafe();

        ProcessRefundCommand command = new ProcessRefundCommand(
                charge.getPaymentIntent(),
                charge.getAmountRefunded(),
                charge.getAmount()
        );

        processRefundUseCase.execute(command);
    }
}