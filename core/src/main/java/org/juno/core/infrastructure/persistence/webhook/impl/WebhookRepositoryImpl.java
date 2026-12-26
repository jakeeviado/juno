/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.persistence.webhook.impl;

import java.util.Optional;
import java.util.UUID;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.port.repository.webhook.WebhookRepository;
import org.juno.core.infrastructure.persistence.webhook.WebhookJpaRepository;
import org.springframework.stereotype.Repository;

/** Spring Data JPA implementation of the outbound {@link WebhookRepository} domain port. */
@Repository
public class WebhookRepositoryImpl implements WebhookRepository {

  private final WebhookJpaRepository webhookJpaRepository;

  /**
   * Constructs a new {@code WebhookRepositoryImpl} with the given JPA repository dependency.
   *
   * @param webhookJpaRepository the Spring Data JPA repository for webhooks
   */
  public WebhookRepositoryImpl(WebhookJpaRepository webhookJpaRepository) {
    this.webhookJpaRepository = webhookJpaRepository;
  }

  @Override
  public PaymentGatewayWebhook save(PaymentGatewayWebhook paymentGatewayWebhook) {
    return webhookJpaRepository.save(paymentGatewayWebhook);
  }

  @Override
  public Optional<PaymentGatewayWebhook> findById(UUID id) {
    return webhookJpaRepository.findById(id);
  }

  @Override
  public Optional<PaymentGatewayWebhook> findByProviderAndEventId(String provider, String eventId) {
    return webhookJpaRepository.findByProviderAndEventId(provider, eventId);
  }
}
