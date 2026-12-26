/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.webhook.settlement;

import org.juno.core.application.command.webhook.PaymentMethodAttachedCommand;
import org.juno.core.application.port.in.webhook.settlement.PaymentMethodAttachedUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Application service for processing payment method attachment notifications. */
@Service
public class PaymentMethodAttachedService implements PaymentMethodAttachedUseCase {

  private static final Logger log = LoggerFactory.getLogger(PaymentMethodAttachedService.class);

  public void handlePaymentMethodAttached(PaymentMethodAttachedCommand command) {
    // TODO: implement payment_method.attached business logic
    log.info(
        "Processing payment method attachment for paymentMethodId: {}, customerId: {}, brand: {}, last4: {}",
        command.paymentMethodId(),
        command.customerId(),
        command.cardBrand(),
        command.cardLast4());

    log.warn(
        "PaymentMethod {} attached to customer {} (brand={}, last4={}) - not yet linked to a Juno wallet owner",
        command.paymentMethodId(),
        command.customerId(),
        command.cardBrand(),
        command.cardLast4());
  }
}
