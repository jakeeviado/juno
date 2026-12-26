/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.auth.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.juno.auth.event.UserEventPublisher;
import org.juno.auth.event.UserRegisteredEvent;
import org.juno.auth.token.IssuedRefreshToken;
import org.juno.auth.token.RefreshTokenStore;
import org.juno.auth.token.TokenPair;
import org.juno.auth.token.TokenService;
import org.juno.auth.token.TokenType;
import org.juno.auth.user.User;
import org.juno.auth.user.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Registration, login, token refresh and logout. */
@Service
public class AuthService {

  private final UserRepository users;
  private final PasswordEncoder passwordEncoder;
  private final TokenService tokens;
  private final RefreshTokenStore refreshTokens;
  private final UserEventPublisher events;

  /** Checked against when the username is unknown, so a miss costs the same as a wrong password. */
  private final String timingEqualizerHash;

  public AuthService(
      UserRepository users,
      PasswordEncoder passwordEncoder,
      TokenService tokens,
      RefreshTokenStore refreshTokens,
      UserEventPublisher events) {
    this.users = users;
    this.passwordEncoder = passwordEncoder;
    this.tokens = tokens;
    this.refreshTokens = refreshTokens;
    this.events = events;
    this.timingEqualizerHash = passwordEncoder.encode(UUID.randomUUID().toString());
  }

  @Transactional
  public User register(String username, String password) {
    String normalized = normalize(username);
    if (users.existsByUsername(normalized)) {
      throw new UsernameTakenException();
    }
    User user = new User(normalized, passwordEncoder.encode(password));
    try {
      users.saveAndFlush(user);
    } catch (DataIntegrityViolationException e) {
      // lost a race against a concurrent registration of the same username
      throw new UsernameTakenException();
    }
    events.publishUserRegistered(
        new UserRegisteredEvent(user.getId(), user.getUsername(), Instant.now().toString()));
    return user;
  }

  @Transactional(readOnly = true)
  public TokenPair login(String username, String password) {
    Optional<User> found = users.findByUsername(normalize(username));
    String hash = found.map(User::getPasswordHash).orElse(timingEqualizerHash);
    boolean matches = passwordEncoder.matches(password, hash);
    if (found.isEmpty() || !matches) {
      throw new InvalidCredentialsException();
    }
    return issuePair(found.get());
  }

  /** Single-use: the presented refresh token is consumed and a new pair is returned. */
  @Transactional(readOnly = true)
  public TokenPair refresh(String refreshToken) {
    Claims claims = parseRefreshToken(refreshToken);
    UUID userId = refreshTokens.consume(claims.getId()).orElseThrow(InvalidTokenException::new);
    User user = users.findById(userId).orElseThrow(InvalidTokenException::new);
    return issuePair(user);
  }

  /** Revokes the refresh token. Idempotent: unknown or invalid tokens are ignored. */
  public void logout(String refreshToken) {
    try {
      refreshTokens.revoke(parseRefreshToken(refreshToken).getId());
    } catch (InvalidTokenException ignored) {
      // nothing to revoke
    }
  }

  private Claims parseRefreshToken(String token) {
    Claims claims;
    try {
      claims = tokens.parse(token);
    } catch (JwtException | IllegalArgumentException e) {
      throw new InvalidTokenException();
    }
    boolean isRefresh =
        TokenType.REFRESH.name().equals(claims.get(TokenService.TOKEN_TYPE_CLAIM, String.class));
    if (!isRefresh || claims.getId() == null) {
      throw new InvalidTokenException();
    }
    return claims;
  }

  private TokenPair issuePair(User user) {
    String accessToken = tokens.issueAccessToken(user);
    IssuedRefreshToken refresh = tokens.issueRefreshToken(user.getId());
    refreshTokens.save(refresh.jti(), user.getId(), tokens.refreshTtl());
    return new TokenPair(accessToken, refresh.token());
  }

  private static String normalize(String username) {
    return username.trim().toLowerCase(Locale.ROOT);
  }
}
