package org.juno.gateway.auth.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.crypto.SecretKey;
import org.juno.gateway.domain.enums.TokenType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Creates and validates signed JSON Web Tokens (JWT) using an HMAC secret key.
 *
 * <p>The secret and token lifetimes are read from {@code jwt.secret}, {@code jwt.expiration} and
 * {@code jwt.refresh-expiration}. The secret must be Base64-encoded and at least 256 bits long.
 */
@Service
public class JwtService {

  /** Name of the claim that distinguishes access tokens from refresh tokens. */
  public static final String TOKEN_TYPE_CLAIM = "token_type";

  /** Name of the claim that holds the user's roles. */
  public static final String ROLES_CLAIM = "roles";

  private final SecretKey signingKey;
  private final long accessExpirationMs;
  private final long refreshExpirationMs;

  /**
   * Creates the service and decodes the signing key once.
   *
   * @param secret Base64-encoded HMAC secret, at least 256 bits
   * @param accessExpirationMs access token lifetime in milliseconds
   * @param refreshExpirationMs refresh token lifetime in milliseconds
   */
  public JwtService(
      @Value("${jwt.secret}") String secret,
      @Value("${jwt.expiration}") long accessExpirationMs,
      @Value("${jwt.refresh-expiration}") long refreshExpirationMs) {
    this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    this.accessExpirationMs = accessExpirationMs;
    this.refreshExpirationMs = refreshExpirationMs;
  }

  /**
   * Generates a short-lived access token with additional custom claims.
   *
   * @param userId the user identifier, stored as the token subject
   * @param extraClaims custom claims to embed in the token (e.g. {@code roles})
   * @return the signed access token
   */
  public String generateAccessToken(String userId, Map<String, Object> extraClaims) {
    return buildToken(extraClaims, userId, accessExpirationMs, TokenType.ACCESS);
  }

  /**
   * Generates a long-lived refresh token with no extra claims.
   *
   * @param userId the user identifier, stored as the token subject
   * @return the signed refresh token
   */
  public String generateRefreshToken(String userId) {
    return buildToken(Map.of(), userId, refreshExpirationMs, TokenType.REFRESH);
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
    return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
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

  /** Builds and signs a token with the given claims, subject, lifetime and type. */
  private String buildToken(
      Map<String, Object> extraClaims, String subject, long expirationMs, TokenType type) {
    long now = System.currentTimeMillis();
    return Jwts.builder()
        .claims(extraClaims)
        .claim(TOKEN_TYPE_CLAIM, type.name())
        .subject(subject)
        .issuedAt(new Date(now))
        .expiration(new Date(now + expirationMs))
        .signWith(signingKey)
        .compact();
  }
}
