/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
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
