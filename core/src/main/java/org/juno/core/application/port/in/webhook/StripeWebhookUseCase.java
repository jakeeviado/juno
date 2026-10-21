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
package org.juno.core.application.port.in.webhook;

import java.util.UUID;
import org.juno.core.application.command.webhook.IngestWebhookCommand;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;

/**
 * Input port interface for receiving, validating, and asynchronously processing Stripe webhooks.
 *
 * @see <a href="https://stripe.com/docs/webhooks">Stripe Webhooks Overview</a>
 */
public interface StripeWebhookUseCase {

  /**
   * Validates and idempotently ingests an incoming Stripe webhook event.
   *
   * @param command webhook ingestion command payload.
   * @return the persisted {@link PaymentGatewayWebhook} entity.
   * @see <a href="https://stripe.com/docs/api/events/object">Stripe Event Object</a>
   */
  PaymentGatewayWebhook receiveEvent(IngestWebhookCommand command);

  /**
   * Processes a stored webhook event asynchronously by its unique identifier.
   *
   * @param webhookId unique webhook identifier.
   */
  void processEvent(UUID webhookId);
}
