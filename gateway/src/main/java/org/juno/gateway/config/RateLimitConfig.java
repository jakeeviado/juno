package org.juno.gateway.config;

import java.security.Principal;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.server.ServerWebExchange;

/**
 * Rate limiter configuration for gateway
 *
 * <p>This configuration is responsible for limiting the rate of incoming requests based on
 * authenticated user or fallback to client’s actual IP address.
 */
@Configuration
public class RateLimitConfig {

  /** Default resolver: limits per authenticated user, falling back to client IP. */
  @Bean
  @Primary
  KeyResolver userKeyResolver() {
    return exchange ->
        exchange.getPrincipal().map(Principal::getName).defaultIfEmpty(clientIp(exchange));
  }

  /** Separate key space for money-moving routes. */
  @Bean
  KeyResolver moneyKeyResolver() {
    return exchange -> userKeyResolver().resolve(exchange).map(key -> "money:" + key);
  }

  // extract IP safely handling proxies (X-Forwarded-For) if behind a load balancer
  private static String clientIp(ServerWebExchange exchange) {
    var xff = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
    if (xff != null && !xff.isEmpty()) {
      return xff.split(",")[0].trim();
    }
    var addr = exchange.getRequest().getRemoteAddress();
    return addr == null ? "unknown" : addr.getAddress().getHostAddress();
  }
}
