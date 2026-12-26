/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.KeyPairGenerator;
import java.time.Duration;
import java.util.Base64;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.juno.auth.config.JwtProperties;
import org.juno.auth.event.UserEventPublisher;
import org.juno.auth.event.UserRegisteredEvent;
import org.juno.auth.token.RefreshTokenStore;
import org.juno.auth.token.TokenPair;
import org.juno.auth.token.TokenService;
import org.juno.auth.user.User;
import org.juno.auth.user.UserRepository;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceTest {

  private UserRepository users;
  private RefreshTokenStore refreshTokens;
  private UserEventPublisher events;
  private PasswordEncoder encoder;
  private AuthService service;

  @BeforeEach
  void setUp() throws Exception {
    users = mock(UserRepository.class);
    refreshTokens = mock(RefreshTokenStore.class);
    events = mock(UserEventPublisher.class);
    encoder = new BCryptPasswordEncoder(4); // low cost keeps the tests fast

    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    String privateKey =
        Base64.getEncoder().encodeToString(generator.generateKeyPair().getPrivate().getEncoded());
    TokenService tokens =
        new TokenService(new JwtProperties(privateKey, Duration.ofMinutes(15), Duration.ofDays(7)));

    service = new AuthService(users, encoder, tokens, refreshTokens, events);
  }

  @Test
  void registerHashesThePasswordNormalizesTheUsernameAndPublishesAnEvent() {
    when(users.existsByUsername("alice")).thenReturn(false);
    when(users.saveAndFlush(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

    User user = service.register("  Alice ", "password123");

    assertThat(user.getUsername()).isEqualTo("alice");
    assertThat(user.getPasswordHash()).isNotEqualTo("password123");
    assertThat(encoder.matches("password123", user.getPasswordHash())).isTrue();
    ArgumentCaptor<UserRegisteredEvent> event = ArgumentCaptor.forClass(UserRegisteredEvent.class);
    verify(events).publishUserRegistered(event.capture());
    assertThat(event.getValue().userId()).isEqualTo(user.getId());
  }

  @Test
  void registerRejectsATakenUsername() {
    when(users.existsByUsername("alice")).thenReturn(true);

    assertThrows(UsernameTakenException.class, () -> service.register("alice", "password123"));
  }

  @Test
  void loginReturnsATokenPairAndStoresTheRefreshTokenId() {
    User user = new User("alice", encoder.encode("password123"));
    when(users.findByUsername("alice")).thenReturn(Optional.of(user));

    TokenPair pair = service.login("Alice", "password123");

    assertThat(pair.accessToken()).isNotBlank();
    assertThat(pair.refreshToken()).isNotBlank();
    verify(refreshTokens).save(anyString(), eq(user.getId()), any(Duration.class));
  }

  @Test
  void loginRejectsAWrongPassword() {
    User user = new User("alice", encoder.encode("password123"));
    when(users.findByUsername("alice")).thenReturn(Optional.of(user));

    assertThrows(InvalidCredentialsException.class, () -> service.login("alice", "wrong-pass"));
  }

  @Test
  void loginRejectsAnUnknownUserWithTheSameError() {
    when(users.findByUsername("ghost")).thenReturn(Optional.empty());

    assertThrows(InvalidCredentialsException.class, () -> service.login("ghost", "password123"));
  }

  @Test
  void refreshConsumesTheOldTokenAndIssuesANewPair() {
    User user = new User("alice", encoder.encode("password123"));
    when(users.findByUsername("alice")).thenReturn(Optional.of(user));
    when(users.findById(user.getId())).thenReturn(Optional.of(user));
    TokenPair first = service.login("alice", "password123");

    ArgumentCaptor<String> jti = ArgumentCaptor.forClass(String.class);
    verify(refreshTokens).save(jti.capture(), eq(user.getId()), any(Duration.class));
    when(refreshTokens.consume(jti.getValue())).thenReturn(Optional.of(user.getId()));

    TokenPair second = service.refresh(first.refreshToken());

    assertThat(second.refreshToken()).isNotEqualTo(first.refreshToken());
    assertThat(second.accessToken()).isNotBlank();
  }

  @Test
  void refreshRejectsAReplayedToken() {
    User user = new User("alice", encoder.encode("password123"));
    when(users.findByUsername("alice")).thenReturn(Optional.of(user));
    TokenPair pair = service.login("alice", "password123");
    when(refreshTokens.consume(anyString())).thenReturn(Optional.empty());

    assertThrows(InvalidTokenException.class, () -> service.refresh(pair.refreshToken()));
  }

  @Test
  void refreshRejectsAnAccessToken() {
    User user = new User("alice", encoder.encode("password123"));
    when(users.findByUsername("alice")).thenReturn(Optional.of(user));
    TokenPair pair = service.login("alice", "password123");

    assertThrows(InvalidTokenException.class, () -> service.refresh(pair.accessToken()));
  }

  @Test
  void logoutRevokesTheRefreshTokenAndIgnoresGarbage() {
    User user = new User("alice", encoder.encode("password123"));
    when(users.findByUsername("alice")).thenReturn(Optional.of(user));
    TokenPair pair = service.login("alice", "password123");

    service.logout(pair.refreshToken());
    service.logout("garbage");

    verify(refreshTokens).revoke(anyString());
  }
}
