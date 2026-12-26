/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.command.webhook;

/**
 * Command containing pre-validated and parsed webhook event details.
 *
 * @param provider payment or service provider name.
 * @param eventId unique event identifier from the provider.
 * @param eventType type or name of the webhook event.
 * @param rawPayload raw JSON payload string.
 */
public record IngestWebhookCommand(
    String provider, String eventId, String eventType, String rawPayload) {
  public IngestWebhookCommand {
    if (provider == null || provider.isBlank())
      throw new IllegalArgumentException("Provider is required");
    if (eventId == null || eventId.isBlank())
      throw new IllegalArgumentException("Event ID is required");
    if (eventType == null || eventType.isBlank())
      throw new IllegalArgumentException("Event type is required");
    if (rawPayload == null || rawPayload.isBlank())
      throw new IllegalArgumentException("Payload is required");
  }
}
