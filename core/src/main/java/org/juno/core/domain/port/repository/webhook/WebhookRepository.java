/*
 * Juno Core: Digital Wallet and Payment Microservice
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
package org.juno.core.domain.port.repository.webhook;

import java.util.Optional;
import java.util.UUID;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;

/** Outbound domain repository port for {@link PaymentGatewayWebhook} persistence. */
public interface WebhookRepository {

  /** Saves or updates a payment gateway webhook. */
  PaymentGatewayWebhook save(PaymentGatewayWebhook paymentGatewayWebhook);

  /** Finds a webhook by its unique ID. */
  Optional<PaymentGatewayWebhook> findById(UUID id);

  /** Finds a webhook by provider and external event ID. */
  Optional<PaymentGatewayWebhook> findByProviderAndEventId(String provider, String id);
}
