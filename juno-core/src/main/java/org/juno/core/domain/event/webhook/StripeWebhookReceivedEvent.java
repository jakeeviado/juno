package org.juno.core.domain.event.webhook;

import java.util.UUID;

/**
 * Domain Event published when a Stripe webhook is successfully received and persisted.
 * <p>
 * Signals the transition from synchronous ingestion to asynchronous background processing,
 * carrying the unique identifier of the stored webhook record.
 * </p>
 *
 * @param webhookId the unique identifier of the persisted webhook entity
 */
public record StripeWebhookReceivedEvent(UUID webhookId) {}
