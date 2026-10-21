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
