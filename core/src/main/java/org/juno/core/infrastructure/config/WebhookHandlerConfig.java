/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.config;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.juno.core.application.port.out.webhook.WebhookEventHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration for building the dynamic webhook event handler registry.
 *
 * <p>Scans all registered {@link WebhookEventHandler} beans in the application context and maps
 * them into a lookup dictionary keyed by their composite provider and event type identifier.
 */
@Configuration
public class WebhookHandlerConfig {

  /**
   * Constructs a thread-safe map registry mapping composite {@code "provider:eventType"} keys to
   * their respective {@link WebhookEventHandler} instance.
   *
   * @param handlers list of all injected {@link WebhookEventHandler} components
   * @return an immutable lookup map of registered webhook handlers
   * @throws IllegalStateException if duplicate handlers are detected for the same provider and
   *     event type key
   */
  @Bean
  public Map<String, WebhookEventHandler> webhookHandlerMap(List<WebhookEventHandler> handlers) {
    return handlers.stream()
        .collect(
            Collectors.toMap(
                h -> h.provider() + ":" + h.eventType(),
                h -> h,
                (existing, replacement) -> {
                  throw new IllegalStateException(
                      String.format(
                          "Duplicate WebhookEventHandler detected for key [%s:%s]",
                          existing.provider(), existing.eventType()));
                }));
  }
}
