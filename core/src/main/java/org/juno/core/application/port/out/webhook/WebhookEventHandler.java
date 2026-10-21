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
package org.juno.core.application.port.out.webhook;

import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;

/**
 * Interface for processing individual webhook event types.
 *
 * <p>Encapsulates domain rules and state transitions for specific gateway event notifications.
 */
public interface WebhookEventHandler {

  /**
   * Identifies the payment gateway provider supported by this handler.
   *
   * @return gateway provider identifier (e.g., {@code stripe}, {@code paymongo}).
   */
  String provider();

  /**
   * Identifies the specific event type supported by this handler.
   *
   * @return supported event type string (e.g., {@code payment_intent.succeeded}).
   */
  String eventType();

  /**
   * Executes business rules for the given webhook event.
   *
   * @param webhook persisted webhook record containing the event payload.
   */
  void handle(PaymentGatewayWebhook webhook);
}
