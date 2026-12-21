/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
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
