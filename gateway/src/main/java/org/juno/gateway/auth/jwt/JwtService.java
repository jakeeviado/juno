package org.juno.gateway.auth.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import javax.crypto.SecretKey;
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

  /** Base64-encoded HMAC secret used to sign and verify tokens. */
  @Value("${jwt.secret}")
  private String secretKey;

  /** Access token lifetime in milliseconds. */
  @Value("${jwt.expiration}")
  private long jwtExpiration;

  /** Refresh token lifetime in milliseconds. */
  @Value("${jwt.refresh-expiration}")
  private long refreshExpiration;

  /**
   * Generates an access token with no extra claims.
   *
   * @param userId the user identifier, stored as the token subject
   * @return the signed access token
   */
  public String generateAccessToken(String userId) {
    return generateAccessToken(userId, Map.of());
  }

  /**
   * Generates an access token with additional custom claims.
   *
   * @param userId the user identifier, stored as the token subject
   * @param extraClaims custom claims to embed in the token
   * @return the signed access token
   */
  public String generateAccessToken(String userId, Map<String, Object> extraClaims) {
    return buildToken(extraClaims, userId, jwtExpiration);
  }

  /**
   * Generates a long-lived refresh token with no extra claims.
   *
   * @param userId the user identifier, stored as the token subject
   * @return the signed refresh token
   */
  public String generateRefreshToken(String userId) {
    return buildToken(Map.of(), userId, refreshExpiration);
  }

  /**
   * Checks whether a token is well-formed, correctly signed and not expired.
   *
   * @param token the JWT to validate
   * @return {@code true} if the token is valid, {@code false} otherwise
   */
  public boolean isTokenValid(String token) {
    try {
      extractAllClaims(token);
      return !isTokenExpired(token);
    } catch (JwtException | IllegalArgumentException e) {
      return false;
    }
  }

  /**
   * Extracts the user identifier (subject) from a token.
   *
   * @param token the JWT to read
   * @return the user identifier
   * @throws JwtException if the token is invalid or expired
   */
  public String extractUserId(String token) {
    return extractClaim(token, Claims::getSubject);
  }

  @SuppressWarnings("unchecked")
  public List<String> extractRoles(String token) {
    List<String> roles = extractClaim(token, c -> c.get("roles", List.class));
    return roles == null ? List.of() : roles;
  }

  /**
   * Extracts a single claim from a token using the given resolver.
   *
   * @param token the JWT to read
   * @param claimsResolver function that selects the desired value from the claims
   * @param <T> the type of the extracted claim
   * @return the extracted claim value
   * @throws JwtException if the token is invalid or expired
   */
  public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
    final Claims claims = extractAllClaims(token);
    return claimsResolver.apply(claims);
  }

  // PRIVATE HELPERS for
  // - building token
  // - validating token expiration
  // - claims extraction
  // - getting signing keys

  private String buildToken(Map<String, Object> extraClaims, String subject, long expirationMs) {
    return Jwts.builder()
        .claims(extraClaims)
        .subject(subject)
        .issuedAt(new Date(System.currentTimeMillis()))
        .expiration(new Date(System.currentTimeMillis() + expirationMs))
        .signWith(getSigningKey())
        .compact();
  }

  private boolean isTokenExpired(String token) {
    return extractClaim(token, Claims::getExpiration).before(new Date());
  }

  private Claims extractAllClaims(String token) {
    return Jwts.parser()
        .verifyWith((SecretKey) getSigningKey())
        .build()
        .parseSignedClaims(token)
        .getPayload();
  }

  private Key getSigningKey() {
    byte[] keyBytes = Decoders.BASE64.decode(secretKey);
    return Keys.hmacShaKeyFor(keyBytes);
  }
}
