/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.gateway.config;

import org.juno.gateway.auth.jwt.JwtAuthenticationManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.AuthenticationWebFilter;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.security.web.server.util.matcher.NegatedServerWebExchangeMatcher;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers;
import reactor.core.publisher.Mono;

/**
 * Reactive security configuration for the gateway.
 *
 * <p>Defines which routes are public, which require authentication, and which require the {@code
 * ADMIN} role. Access tokens are verified with the auth service's public key; tokens are issued by
 * the auth service, never by the gateway.
 */
@Configuration
@EnableWebFluxSecurity
class SecurityConfig {

  /**
   * Builds the security filter chain applied to all incoming requests.
   *
   * <p>Access rules, evaluated in order:
   *
   * <ul>
   *   <li>Webhook receivers, the auth endpoints (login, register, refresh, logout), the health
   *       endpoint and fallback routes are public. Webhooks are authenticated by the core service
   *       through provider signature verification instead.
   *   <li>Admin and reversal endpoints require the {@code ADMIN} role.
   *   <li>All other {@code /api/v1/**} endpoints require an authenticated user.
   *   <li>Anything else is denied.
   * </ul>
   *
   * <p>CSRF, HTTP Basic and form login are disabled because the gateway serves a stateless
   * token-based API.
   *
   * @param http the reactive security builder provided by Spring
   * @return the configured security filter chain
   */
  @Bean
  SecurityWebFilterChain chain(
      ServerHttpSecurity http, JwtAuthenticationManager authenticationManager) {

    AuthenticationWebFilter jwtFilter = new AuthenticationWebFilter(authenticationManager);

    jwtFilter.setServerAuthenticationConverter(
        exchange -> {
          String header = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
          if (header == null || !header.startsWith("Bearer ")) {
            return Mono.empty();
          }
          String token = header.substring(7);
          return Mono.just(new UsernamePasswordAuthenticationToken(token, token));
        });

    jwtFilter.setSecurityContextRepository(NoOpServerSecurityContextRepository.getInstance());

    // Never try to authenticate the auth endpoints: a stale Bearer token left on a login or
    // refresh call must not turn into a 401 on a public route.
    jwtFilter.setRequiresAuthenticationMatcher(
        new NegatedServerWebExchangeMatcher(
            ServerWebExchangeMatchers.pathMatchers("/api/v1/auth/**")));

    return http.csrf(ServerHttpSecurity.CsrfSpec::disable)
        .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
        .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
        .authorizeExchange(
            ex ->
                ex.pathMatchers(
                        "/api/v1/webhooks/**",
                        "/api/v1/auth/**",
                        "/actuator/health",
                        "/fallback/**")
                    .permitAll()
                    .pathMatchers("/api/v1/admin/**", "/api/v1/reversals/**")
                    .hasRole("ADMIN")
                    .pathMatchers("/api/v1/**")
                    .authenticated()
                    .anyExchange()
                    .denyAll())
        .addFilterAt(jwtFilter, SecurityWebFiltersOrder.AUTHENTICATION)
        .build();
  }
}
