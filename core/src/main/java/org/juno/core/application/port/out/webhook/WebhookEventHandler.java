/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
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
