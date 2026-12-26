/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.gateway.auth.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Verifies RS256-signed JSON Web Tokens issued by the auth service.
 *
 * <p>Only the public key lives here, read from {@code jwt.public-key} (Base64 of the X.509 DER
 * key). The gateway cannot create tokens. Because verification uses an RSA key, tokens signed with
 * any other algorithm (including {@code none} and HMAC) are rejected.
 */
@Service
public class JwtService {

  /** Name of the claim that distinguishes access tokens from refresh tokens. */
  public static final String TOKEN_TYPE_CLAIM = "token_type";

  /** Name of the claim that holds the user's roles. */
  public static final String ROLES_CLAIM = "roles";

  private final PublicKey publicKey;

  /**
   * Creates the service and decodes the verification key once.
   *
   * @param publicKeyBase64 Base64-encoded X.509 DER RSA public key
   */
  public JwtService(@Value("${jwt.public-key}") String publicKeyBase64) {
    this.publicKey = parsePublicKey(publicKeyBase64);
  }

  /**
   * Verifies the token signature and expiry, and returns its claims.
   *
   * @param token the JWT to parse
   * @return the verified claims
   * @throws JwtException if the token is malformed, tampered with or expired
   * @throws IllegalArgumentException if the token is null or blank
   */
  public Claims parseClaims(String token) {
    return Jwts.parser().verifyWith(publicKey).build().parseSignedClaims(token).getPayload();
  }

  /**
   * Reads the roles from already-verified claims.
   *
   * @param claims claims returned by {@link #parseClaims(String)}
   * @return the roles, or an empty list if the token has none
   */
  @SuppressWarnings("unchecked")
  public static List<String> rolesFrom(Claims claims) {
    List<String> roles = claims.get(ROLES_CLAIM, List.class);
    return roles == null ? List.of() : roles;
  }

  private static PublicKey parsePublicKey(String base64) {
    if (base64 == null || base64.isBlank()) {
      throw new IllegalStateException("jwt.public-key is not set. Run scripts/gen-jwt-keys.sh.");
    }
    try {
      byte[] der = Base64.getDecoder().decode(base64.replaceAll("\\s", ""));
      return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(der));
    } catch (GeneralSecurityException | IllegalArgumentException e) {
      throw new IllegalStateException(
          "jwt.public-key must be a Base64 X.509 RSA public key (DER)", e);
    }
  }
}
