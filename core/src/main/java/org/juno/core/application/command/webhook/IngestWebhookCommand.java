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
