/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.messaging.dto;

import java.util.UUID;

/**
 * Wire format of the auth service's {@code user.registered} event.
 *
 * <p>Deliberately a local copy rather than a shared class: the JSON field names are the contract
 * between the two services, so they can be deployed independently. Unknown fields are ignored.
 *
 * @param userId id of the new user, used as the wallet's owner id
 * @param username the new user's username (unused here)
 * @param occurredAt ISO-8601 UTC timestamp (unused here)
 */
public record UserRegisteredMessage(UUID userId, String username, String occurredAt) {}
