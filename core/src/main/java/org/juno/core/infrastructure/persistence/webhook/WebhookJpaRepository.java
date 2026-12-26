/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.persistence.webhook;

import java.util.Optional;
import java.util.UUID;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Spring Data JPA repository for persistent {@link PaymentGatewayWebhook} storage. */
@Repository
public interface WebhookJpaRepository extends JpaRepository<PaymentGatewayWebhook, UUID> {

  /** Finds a webhook by its provider name and external event ID. */
  Optional<PaymentGatewayWebhook> findByProviderAndEventId(String provider, String eventId);
}
