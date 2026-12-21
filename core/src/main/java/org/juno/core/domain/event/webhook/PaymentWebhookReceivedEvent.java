/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.core.domain.event.webhook;

import java.util.UUID;

/**
 * Domain Event published when a provider's webhook is successfully received and persisted.
 *
 * <p>Signals the transition from synchronous ingestion to asynchronous background processing,
 * carrying the unique identifier of the stored webhook record.
 *
 * @param webhookId the unique identifier of the persisted webhook entity
 */
public record PaymentWebhookReceivedEvent(UUID webhookId) {}
