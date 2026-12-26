/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.gateway.auth.jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

  private KeyPair authServiceKeys;
  private JwtService jwtService;

  @BeforeEach
  void setUp() throws Exception {
    authServiceKeys = newKeyPair();
    jwtService =
        new JwtService(
            Base64.getEncoder().encodeToString(authServiceKeys.getPublic().getEncoded()));
  }

  @Test
  void acceptsATokenSignedByTheAuthServiceKey() {
    String token = sign(authServiceKeys, 60_000);

    Claims claims = jwtService.parseClaims(token);

    assertThat(claims.getSubject()).isEqualTo("user-1");
    assertThat(JwtService.rolesFrom(claims)).containsExactly("USER");
  }

  @Test
  void rejectsATokenSignedByAnotherKey() throws Exception {
    String forged = sign(newKeyPair(), 60_000);

    assertThrows(JwtException.class, () -> jwtService.parseClaims(forged));
  }

  @Test
  void rejectsAnExpiredToken() {
    String expired = sign(authServiceKeys, -60_000);

    assertThrows(JwtException.class, () -> jwtService.parseClaims(expired));
  }

  @Test
  void rejectsAnHmacTokenSignedWithThePublicKeyBytes() {
    // classic algorithm-confusion attack: the public key is not secret, so an attacker can use
    // its bytes as an HMAC secret
    String forged =
        Jwts.builder()
            .subject("user-1")
            .expiration(new Date(System.currentTimeMillis() + 60_000))
            .signWith(Keys.hmacShaKeyFor(authServiceKeys.getPublic().getEncoded()))
            .compact();

    assertThrows(JwtException.class, () -> jwtService.parseClaims(forged));
  }

  @Test
  void rejectsAnUnsignedToken() {
    String unsigned =
        Jwts.builder()
            .subject("user-1")
            .expiration(new Date(System.currentTimeMillis() + 60_000))
            .compact();

    assertThrows(JwtException.class, () -> jwtService.parseClaims(unsigned));
  }

  @Test
  void failsFastOnAnInvalidPublicKey() {
    assertThrows(IllegalStateException.class, () -> new JwtService("not-a-key"));
    assertThrows(IllegalStateException.class, () -> new JwtService(""));
  }

  private static String sign(KeyPair keys, long ttlMillis) {
    return Jwts.builder()
        .subject("user-1")
        .claim(JwtService.ROLES_CLAIM, List.of("USER"))
        .claim(JwtService.TOKEN_TYPE_CLAIM, "ACCESS")
        .expiration(new Date(System.currentTimeMillis() + ttlMillis))
        .signWith(keys.getPrivate(), Jwts.SIG.RS256)
        .compact();
  }

  private static KeyPair newKeyPair() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    return generator.generateKeyPair();
  }
}
