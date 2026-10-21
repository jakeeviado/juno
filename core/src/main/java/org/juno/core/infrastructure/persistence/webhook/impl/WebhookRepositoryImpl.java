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
