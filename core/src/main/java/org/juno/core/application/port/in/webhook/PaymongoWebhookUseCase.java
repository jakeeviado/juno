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

/** Input port interface for receiving and processing PayMongo webhook notifications. */
public interface PaymongoWebhookUseCase {

  /**
   * Validates and ingests an incoming PayMongo webhook event.
   *
   * @param command webhook ingestion command payload.
   * @return the existing {@link PaymentGatewayWebhook} if duplicate, or the newly persisted entity.
   */
  PaymentGatewayWebhook receiveEvent(IngestWebhookCommand command);

  /**
   * Asynchronously executes the event handler pipeline for a persisted webhook.
   *
   * @param webhookId unique webhook identifier.
   */
  void processEvent(UUID webhookId);
}
