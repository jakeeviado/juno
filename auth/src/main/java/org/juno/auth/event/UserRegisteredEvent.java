/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.auth.event;

import java.util.UUID;

/**
 * Published to {@code user.registered} when an account is created. Core consumes it to open the
 * user's wallet, with {@code userId} as the wallet's owner id.
 *
 * <p>This is a cross-service contract: renaming a field breaks core's consumer.
 *
 * @param userId the new user's id
 * @param username the normalized username
 * @param occurredAt ISO-8601 UTC timestamp
 */
public record UserRegisteredEvent(UUID userId, String username, String occurredAt) {}
