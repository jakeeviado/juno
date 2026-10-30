package org.juno.gateway.auth.jwt;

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

    if (!jwtService.isTokenValid(token)) {
      return Mono.error(new BadCredentialsException("Invalid or expired token"));
    }

    var authorities =
        jwtService.extractRoles(token).stream()
            .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
            .toList();

    return Mono.just(
        new UsernamePasswordAuthenticationToken(
            jwtService.extractUserId(token), token, authorities));
  }
}
