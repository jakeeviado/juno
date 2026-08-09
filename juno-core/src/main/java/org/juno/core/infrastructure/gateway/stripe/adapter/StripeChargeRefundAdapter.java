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
package org.juno.core.infrastructure.gateway.stripe.adapter;

import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.model.Charge;
import com.stripe.model.Event;
import org.juno.core.application.command.webhook.RefundCommand;
import org.juno.core.application.service.webhook.settlement.RefundService;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.application.port.out.webhook.WebhookEventHandler;
import org.juno.core.application.port.in.webhook.settlement.RefundUseCase;
import org.juno.core.infrastructure.gateway.shared.PaymentGatewayProvider;
import org.juno.core.infrastructure.gateway.stripe.constant.StripeEventTypes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

/**
 * Stripe adapter responsible for processing charge refund webhook events.
 */
@Component
public class StripeChargeRefundAdapter implements WebhookEventHandler {

    private static final Logger log = LoggerFactory.getLogger(StripeChargeRefundAdapter.class);
    private final RefundUseCase refundUseCase;
    private final ObjectMapper objectMapper;
    private final UUID stripeFloatWalletId;

    /**
     * Constructs a new {@link StripeChargeRefundAdapter}.
     *
     * @param refundUseCase       use case for processing charge refund settlements
     * @param objectMapper        objectMapper instance for JSON deserialization
     * @param stripeFloatWalletId UUID of Stripe's designated float/clearing wallet
     */
    public StripeChargeRefundAdapter(
            RefundUseCase refundUseCase,
            ObjectMapper objectMapper,
            @Value("${stripe.float-wallet-id}") UUID stripeFloatWalletId) {
        this.refundUseCase = refundUseCase;
        this.objectMapper = objectMapper;
        this.stripeFloatWalletId = stripeFloatWalletId;
    }

    /** {@inheritDoc} */
    @Override
    public String provider() {
        return PaymentGatewayProvider.STRIPE.getValue();
    }

    /** {@inheritDoc} */
    @Override
    public String eventType() {
        return StripeEventTypes.CHARGE_REFUNDED;
    }

    /**
     * Deserializes the Stripe {@link Event} payload into a {@link Charge} object and triggers
     * the {@link RefundService}.
     *
     * @param webhook the persisted webhook entity containing the raw event payload
     * @throws RuntimeException if JSON parsing or Stripe event object deserialization fails
     */
    @Override
    public void handle(PaymentGatewayWebhook webhook) {
        log.info("Parsing {} for event: {}", StripeEventTypes.CHARGE_REFUNDED, webhook.getEventId());
        try {
            Event event = objectMapper.readValue(webhook.getPayload(), Event.class);
            Charge charge = (Charge) event.getDataObjectDeserializer().deserializeUnsafe();

            RefundCommand command = new RefundCommand(
                    stripeFloatWalletId,
                    charge.getPaymentIntent(),
                    charge.getAmountRefunded(),
                    charge.getAmount()
            );

            refundUseCase.handleRefund(command);
        } catch (JacksonException | EventDataObjectDeserializationException e) {
            log.error("Failed to parse Stripe charge refund webhook payload for event: {}", webhook.getEventId(), e);
            throw new RuntimeException(e);
        }
    }
}