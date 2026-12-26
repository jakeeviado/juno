/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.auth.token;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * Allow-list of live refresh tokens, keyed by token id (jti).
 *
 * <p>A refresh token is only valid while its id is stored here. {@link #consume} reads and deletes
 * in one atomic step, so each refresh token works exactly once and a replayed one is rejected.
 */
@Component
public class RefreshTokenStore {

  private static final String PREFIX = "auth:refresh:";

  private final StringRedisTemplate redis;

  public RefreshTokenStore(StringRedisTemplate redis) {
    this.redis = redis;
  }

  public void save(String jti, UUID userId, Duration ttl) {
    redis.opsForValue().set(PREFIX + jti, userId.toString(), ttl);
  }

  /** Returns the owning user id and removes the entry, or empty if unknown, used or expired. */
  public Optional<UUID> consume(String jti) {
    String userId = redis.opsForValue().getAndDelete(PREFIX + jti);
    return userId == null ? Optional.empty() : Optional.of(UUID.fromString(userId));
  }

  public void revoke(String jti) {
    redis.delete(PREFIX + jti);
  }
}
