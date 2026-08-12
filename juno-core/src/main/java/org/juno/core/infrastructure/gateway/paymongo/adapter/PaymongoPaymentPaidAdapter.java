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
import org.juno.core.application.port.in.webhook.settlement.PaymentSuccessUseCase;
import org.juno.core.application.port.out.webhook.WebhookEventHandler;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.infrastructure.gateway.paymongo.constant.PaymongoEventTypes;
import org.juno.core.infrastructure.gateway.paymongo.dto.PaymongoEventPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Paymongo adapter responsible for handling successful payment paid webhook events.
 */
public class PaymongoPaymentPaidAdapter implements WebhookEventHandler {

    private static final Logger log = LoggerFactory.getLogger(PaymongoPaymentPaidAdapter.class);
    private final ObjectMapper objectMapper;
    private final PaymentSuccessUseCase paymentSuccessUseCase;
    private final UUID paymongoFloatWalletId;
    private final UUID feeWalletId;

    /**
     * Constructs a new {@link PaymongoPaymentPaidAdapter}.
     *
     * @param objectMapper objectMapper instance for JSON deserialization
     * @param paymentSuccessUseCase use case for executing payment settlement logic
     * @param paymongoFloatWalletId UUID of Paymongo's designated float/clearing wallet
     * @param feeWalletId UUID of the platform's designated fee collection wallet
     */
    public PaymongoPaymentPaidAdapter(
            ObjectMapper objectMapper,
            PaymentSuccessUseCase paymentSuccessUseCase,
            @Value("${paymongo.float-wallet-id}") UUID paymongoFloatWalletId,
            @Value("${juno.fee-wallet-id}") UUID feeWalletId)
    {
        this.objectMapper = objectMapper;
        this.paymentSuccessUseCase = paymentSuccessUseCase;
        this.paymongoFloatWalletId = paymongoFloatWalletId;
        this.feeWalletId = feeWalletId;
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
     * the {@link PaymentSuccessUseCase}.
     *
     * @param webhook the persisted webhook entity containing the raw event payload
     * @throws RuntimeException if JSON parsing fails
     */
    @Override
    public void handle(PaymentGatewayWebhook webhook) {
        try {
            PaymongoEventPayload eventPayload = objectMapper.readValue(webhook.getPayload(), PaymongoEventPayload.class);
            PaymentSuccessCommand paidCommand = new PaymentSuccessCommand(
                    eventPayload.data().id(),
                    paymongoFloatWalletId,
                    feeWalletId
            );
            paymentSuccessUseCase.handleSuccessfulPayment(paidCommand);
        } catch (JsonMappingException e) {
            log.error("Failed to map Paymongo webhook payload: {}", e.getMessage(), e);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}