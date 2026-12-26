/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Global filter that forwards the authenticated user's identity to downstream services.
 *
 * <p>Any client-supplied {@code X-User-Id} header is always removed. If the request is
 * authenticated, the header is set again from the verified JWT subject, so downstream services can
 * trust it as long as they are reachable only through the gateway.
 */
@Component
public class IdentityForwardingGlobalFilter implements GlobalFilter, Ordered {

  private static final String USER_ID_HEADER = "X-User-Id";

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    return exchange
        .getPrincipal()
        .cast(Authentication.class)
        .filter(auth -> auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken))
        .map(auth -> withIdentity(exchange, auth.getName()))
        .switchIfEmpty(Mono.fromSupplier(() -> withIdentity(exchange, null)))
        .flatMap(chain::filter);
  }

  /** strips any client-supplied identity header, then sets the verified one if present. */
  private ServerWebExchange withIdentity(ServerWebExchange exchange, String userId) {
    ServerHttpRequest request =
        exchange
            .getRequest()
            .mutate()
            .headers(
                headers -> {
                  headers.remove(USER_ID_HEADER);
                  if (userId != null) {
                    headers.set(USER_ID_HEADER, userId);
                  }
                })
            .build();
    return exchange.mutate().request(request).build();
  }

  @Override
  public int getOrder() {
    return 0;
  }
}
