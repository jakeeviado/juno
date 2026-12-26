/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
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
