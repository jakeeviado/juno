/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.gateway.auth.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.juno.gateway.domain.enums.TokenType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationManager implements ReactiveAuthenticationManager {

  private final JwtService jwtService;

  JwtAuthenticationManager(JwtService jwtService) {
    this.jwtService = jwtService;
  }

  @Override
  public Mono<Authentication> authenticate(Authentication authentication) {
    String token = authentication.getCredentials().toString();

    Claims claims;
    try {
      claims = jwtService.parseClaims(token);
    } catch (JwtException | IllegalArgumentException e) {
      return Mono.error(new BadCredentialsException("Invalid or expired token", e));
    }

    if (!TokenType.ACCESS.name().equals(claims.get(JwtService.TOKEN_TYPE_CLAIM, String.class))) {
      return Mono.error(new BadCredentialsException("Access token required"));
    }

    var authorities =
        JwtService.rolesFrom(claims).stream()
            .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
            .toList();

    return Mono.just(
        new UsernamePasswordAuthenticationToken(claims.getSubject(), token, authorities));
  }
}
