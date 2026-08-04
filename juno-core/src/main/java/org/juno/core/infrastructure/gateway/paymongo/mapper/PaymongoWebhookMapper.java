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
package org.juno.core.infrastructure.gateway.paymongo.mapper;

import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.infrastructure.gateway.paymongo.dto.PaymongoEventPayload;
import org.juno.core.infrastructure.gateway.shared.PaymentGatewayProvider;
import org.springframework.stereotype.Component;

import java.time.Instant;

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