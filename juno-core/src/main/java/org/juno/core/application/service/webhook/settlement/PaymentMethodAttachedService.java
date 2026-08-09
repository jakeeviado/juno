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
package org.juno.core.application.service.webhook.settlement;

import org.juno.core.application.command.webhook.PaymentMethodAttachedCommand;
import org.juno.core.application.port.in.webhook.settlement.PaymentMethodAttachedUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Application Use Case responsible for processing payment method attachment notifications.
 */
@Service
public class PaymentMethodAttachedService implements PaymentMethodAttachedUseCase {

    private static final Logger log = LoggerFactory.getLogger(PaymentMethodAttachedService.class);

    /**
     * Executes the payment method attachment workflow.
     *
     * @param command the command containing details of the attached payment method
     */
    public void handlePaymentMethodAttached(PaymentMethodAttachedCommand command) {
        // TODO: implement payment_method.attached business logic
        log.info("Processing payment method attachment for paymentMethodId: {}, customerId: {}, brand: {}, last4: {}",
                command.paymentMethodId(),
                command.customerId(),
                command.cardBrand(),
                command.cardLast4());

        log.warn("PaymentMethod {} attached to customer {} (brand={}, last4={}) - not yet linked to a Juno wallet owner",
                command.paymentMethodId(),
                command.customerId(),
                command.cardBrand(),
                command.cardLast4());
    }
}