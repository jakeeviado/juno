/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.auth.token;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.juno.auth.config.JwtProperties;
import org.juno.auth.user.User;
import org.springframework.stereotype.Service;

/**
 * Signs and verifies JWTs with RS256.
 *
 * <p>This service is the only holder of the private key. The gateway verifies tokens with the
 * matching public key and can never mint one.
 */
@Service
public class TokenService {

  /** Claim that tells access tokens and refresh tokens apart. */
  public static final String TOKEN_TYPE_CLAIM = "token_type";

  /** Claim that holds the user's roles. */
  public static final String ROLES_CLAIM = "roles";

  private final PrivateKey privateKey;
  private final PublicKey publicKey;
  private final Duration accessTtl;
  private final Duration refreshTtl;

  public TokenService(JwtProperties properties) {
    this.privateKey = parsePrivateKey(properties.privateKey());
    this.publicKey = derivePublicKey(privateKey);
    this.accessTtl = properties.accessTtl();
    this.refreshTtl = properties.refreshTtl();
  }

  public Duration refreshTtl() {
    return refreshTtl;
  }

  /** Short-lived token the gateway accepts on API calls. Subject is the user id. */
  public String issueAccessToken(User user) {
    return build(
        user.getId().toString(),
        accessTtl,
        TokenType.ACCESS,
        null,
        Map.of(ROLES_CLAIM, List.of(user.getRole())));
  }

  /** Long-lived token that can only be exchanged for a new pair at {@code /auth/refresh}. */
  public IssuedRefreshToken issueRefreshToken(UUID userId) {
    String jti = UUID.randomUUID().toString();
    String token = build(userId.toString(), refreshTtl, TokenType.REFRESH, jti, Map.of());
    return new IssuedRefreshToken(token, jti);
  }

  /**
   * Verifies signature and expiry and returns the claims.
   *
   * @throws JwtException if the token is malformed, tampered with or expired
   * @throws IllegalArgumentException if the token is null or blank
   */
  public Claims parse(String token) {
    return Jwts.parser().verifyWith(publicKey).build().parseSignedClaims(token).getPayload();
  }

  private String build(
      String subject, Duration ttl, TokenType type, String jti, Map<String, Object> extraClaims) {
    Instant now = Instant.now();
    JwtBuilder builder =
        Jwts.builder()
            .claims(extraClaims)
            .claim(TOKEN_TYPE_CLAIM, type.name())
            .subject(subject)
            .issuedAt(Date.from(now))
            .expiration(Date.from(now.plus(ttl)));
    if (jti != null) {
      builder.id(jti);
    }
    return builder.signWith(privateKey, Jwts.SIG.RS256).compact();
  }

  private static PrivateKey parsePrivateKey(String base64) {
    if (base64 == null || base64.isBlank()) {
      throw new IllegalStateException("jwt.private-key is not set. Run scripts/gen-jwt-keys.sh.");
    }
    try {
      byte[] der = Base64.getDecoder().decode(base64.replaceAll("\\s", ""));
      return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(der));
    } catch (GeneralSecurityException | IllegalArgumentException e) {
      throw new IllegalStateException(
          "jwt.private-key must be a Base64 PKCS#8 RSA private key (DER)", e);
    }
  }

  private static PublicKey derivePublicKey(PrivateKey key) {
    if (!(key instanceof RSAPrivateCrtKey crt)) {
      throw new IllegalStateException("jwt.private-key must be an RSA key with CRT parameters");
    }
    try {
      return KeyFactory.getInstance("RSA")
          .generatePublic(new RSAPublicKeySpec(crt.getModulus(), crt.getPublicExponent()));
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException("Could not derive the public key", e);
    }
  }
}
