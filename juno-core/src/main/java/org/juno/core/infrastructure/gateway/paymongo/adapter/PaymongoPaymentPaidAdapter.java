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
package org.juno.core.infrastructure.gateway.paymongo.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.juno.core.application.command.webhook.PaymentSuccessCommand;
import org.juno.core.application.service.webhook.settlement.PaymentSuccessService;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.application.port.out.webhook.WebhookEventHandler;
import org.juno.core.application.port.in.webhook.settlement.PaymentSuccessUseCase;
import org.juno.core.infrastructure.gateway.paymongo.constant.PaymongoEventTypes;
import org.juno.core.infrastructure.gateway.paymongo.dto.PaymongoEventPayload;
import org.juno.core.infrastructure.gateway.shared.PaymentGatewayProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import java.util.UUID;

/**
 * Paymongo adapter responsible for handling successful payment paid webhook events.
 */
public class PaymongoPaymentPaidAdapter implements WebhookEventHandler {

    private static final Logger log = LoggerFactory.getLogger(PaymongoPaymentPaidAdapter.class);
    private final ObjectMapper objectMapper;
    private final PaymentSuccessUseCase paymentSuccessUseCase;
    private final UUID paymongoFloatWalletId;

    /**
     * Constructs a new {@link PaymongoPaymentPaidAdapter}.
     *
     * @param paymentSuccessUseCase use case for executing payment settlement logic
     * @param objectMapper                 objectMapper instance for JSON deserialization
     * @param paymongoFloatWalletId        UUID of Paymongo's designated float/clearing wallet
     */
    public PaymongoPaymentPaidAdapter(
            ObjectMapper objectMapper, PaymentSuccessUseCase paymentSuccessUseCase,
            @Value("${paymongo.float-wallet-id}") UUID paymongoFloatWalletId)
    {
        this.objectMapper = objectMapper;
        this.paymentSuccessUseCase = paymentSuccessUseCase;
        this.paymongoFloatWalletId = paymongoFloatWalletId;
    }

    /** {@inheritDoc} */
    @Override
    public String provider() {
        return PaymentGatewayProvider.PAYMONGO.getValue();
    }

    /** {@inheritDoc} */
    @Override
    public String eventType() {
        return PaymongoEventTypes.PAYMENT_PAID;
    }

    /**
     * Deserializes the Paymongo webhook payload into a {@link PaymongoEventPayload} object and triggers
     * the {@link PaymentSuccessService}.
     *
     * @param webhook the persisted webhook entity containing the raw event payload
     * @throws RuntimeException if JSON parsing fails
     */
    @Override
    public void handle(PaymentGatewayWebhook webhook) {
        try {
            PaymongoEventPayload eventPayload = objectMapper.readValue(webhook.getPayload(), PaymongoEventPayload.class);
            PaymentSuccessCommand paidCommand = new PaymentSuccessCommand(
                    paymongoFloatWalletId,
                    eventPayload.data().id()
            );
            paymentSuccessUseCase.handleSuccessfulPayment(paidCommand);
        } catch (JsonMappingException e) {
            log.error("{}", String.valueOf(e));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
