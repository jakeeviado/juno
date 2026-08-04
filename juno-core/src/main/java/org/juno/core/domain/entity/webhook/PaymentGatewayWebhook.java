/*
 * Juno Core - Payment & Wallet Engine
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
package org.juno.core.domain.entity.webhook;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain entity representing an audited payment gateway webhook event.
 * <p>
 * Serves as an immutable record of incoming webhook notifications received from external payment providers
 * (e.g., Stripe, Paymongo) for idempotency tracking, event-driven asynchronous processing, and audit logging.
 * </p>
 */
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "payment_gateway_webhooks",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_webhook_event_id",
                columnNames = {"provider", "event_id"}
        )
)
public class PaymentGatewayWebhook {

    /**
     * Primary key identifier for the webhook database record.
     */
    @Id
    @GeneratedValue
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /**
     * The unique identifier string of the payment gateway provider (e.g., {@code stripe}, {@code paymongo}).
     */
    @Column(name = "provider", nullable = false, length = 50)
    private String provider;

    /**
     * The type of event emitted by the payment gateway (e.g., {@code payment_intent.succeeded}, {@code payment.paid}).
     */
    @Column(name = "event_type", nullable = false)
    private String eventType;

    /**
     * The vendor-assigned unique event identifier used to enforce duplicate-event idempotency.
     */
    @Column(name = "event_id", nullable = false)
    private String eventId;

    /**
     * The unparsed JSON request payload stored as Postgres {@code jsonb} for auditing and deserialization.
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", nullable = false, columnDefinition = "jsonb")
    private String payload;

    /**
     * Flag indicating whether the webhook event logic has been executed successfully.
     */
    @Builder.Default
    @Column(name = "processed", nullable = false)
    private boolean processed = false;

    /**
     * Timestamp recording when the webhook was successfully processed by the domain handler.
     */
    @Column(name = "processed_at")
    private Instant processedAt;

    /**
     * Detailed exception message or context if handler execution fails.
     */
    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    /**
     * Timestamp recording when the raw webhook request was received and saved.
     */
    @Builder.Default
    @Column(name = "received_at", nullable = false)
    private Instant receivedAt = Instant.now();
}
