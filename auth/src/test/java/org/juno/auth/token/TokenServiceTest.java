/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.auth.token;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Duration;
import java.util.Base64;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.juno.auth.config.JwtProperties;
import org.juno.auth.user.User;

class TokenServiceTest {

  private KeyPair keyPair;
  private TokenService tokens;

  @BeforeEach
  void setUp() throws Exception {
    keyPair = newKeyPair();
    tokens = new TokenService(propertiesFor(keyPair));
  }

  @Test
  void accessTokenIsVerifiableWithThePublicKeyAndCarriesRoles() {
    User user = new User("alice", "hash");

    String token = tokens.issueAccessToken(user);

    Claims claims =
        Jwts.parser().verifyWith(keyPair.getPublic()).build().parseSignedClaims(token).getPayload();
    assertThat(claims.getSubject()).isEqualTo(user.getId().toString());
    assertThat(claims.get(TokenService.TOKEN_TYPE_CLAIM, String.class)).isEqualTo("ACCESS");
    assertThat(claims.get(TokenService.ROLES_CLAIM, java.util.List.class)).containsExactly("USER");
  }

  @Test
  void refreshTokenCarriesTypeAndJti() {
    UUID userId = UUID.randomUUID();

    IssuedRefreshToken refresh = tokens.issueRefreshToken(userId);

    Claims claims = tokens.parse(refresh.token());
    assertThat(claims.getSubject()).isEqualTo(userId.toString());
    assertThat(claims.getId()).isEqualTo(refresh.jti());
    assertThat(claims.get(TokenService.TOKEN_TYPE_CLAIM, String.class)).isEqualTo("REFRESH");
  }

  @Test
  void tokenSignedWithAnotherKeyIsRejected() throws Exception {
    TokenService other = new TokenService(propertiesFor(newKeyPair()));

    String forged = other.issueAccessToken(new User("mallory", "hash"));

    assertThrows(JwtException.class, () -> tokens.parse(forged));
  }

  @Test
  void invalidPrivateKeyFailsFast() {
    JwtProperties bad = new JwtProperties("not-a-key", Duration.ofMinutes(15), Duration.ofDays(7));

    assertThrows(IllegalStateException.class, () -> new TokenService(bad));
  }

  private static KeyPair newKeyPair() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    return generator.generateKeyPair();
  }

  private static JwtProperties propertiesFor(KeyPair pair) {
    String base64 = Base64.getEncoder().encodeToString(pair.getPrivate().getEncoded());
    return new JwtProperties(base64, Duration.ofMinutes(15), Duration.ofDays(7));
  }
}
