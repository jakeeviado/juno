/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.core.infrastructure.gateway.paymongo.mapper;

import java.time.Instant;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.infrastructure.gateway.paymongo.dto.PaymongoEventPayload;
import org.springframework.stereotype.Component;

@Component
public class PaymongoWebhookMapper {
  public PaymentGatewayWebhook toEntity(PaymongoEventPayload payloadMap, String rawPayload) {
    return PaymentGatewayWebhook.builder()
        .provider(PaymentGatewayProvider.PAYMONGO.getValue())
        .eventId(payloadMap.data().id())
        .eventType(payloadMap.data().attributes().type())
        .payload(rawPayload)
        .receivedAt(Instant.now())
        .processed(false)
        .build();
  }
}
