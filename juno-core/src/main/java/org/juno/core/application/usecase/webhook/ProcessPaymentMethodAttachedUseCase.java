package org.juno.core.application.usecase.webhook;

import org.juno.core.application.command.webhook.ProcessPaymentMethodAttachedCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Application Use Case responsible for processing payment method attachment notifications.
 */
@Service
public class ProcessPaymentMethodAttachedUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProcessPaymentMethodAttachedUseCase.class);

    public void execute(ProcessPaymentMethodAttachedCommand command) {
        // TODO: implement payment_method.attached business logic
        log.info("PaymentMethod {} attached to customer {} (brand={}, last4={}) - not yet linked to a Juno wallet owner!!!",
                command.paymentMethodId(),
                command.customerId(),
                command.cardBrand(),
                command.cardLast4());
    }
}