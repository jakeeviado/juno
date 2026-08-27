/*
 * Juno Core - Payment & Wallet Engine
 * Copyright (C) 2026 Jake Viado
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.juno.core.infrastructure.config;

import org.juno.core.application.port.out.webhook.WebhookEventHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Spring configuration for building the dynamic webhook event handler registry.
 * <p>
 * Scans all registered {@link WebhookEventHandler} beans in the application context and maps them
 * into a lookup dictionary keyed by their composite provider and event type identifier.
 * </p>
 */
@Configuration
public class WebhookHandlerConfig {

    /**
     * Constructs a thread-safe map registry mapping composite {@code "provider:eventType"} keys
     * to their respective {@link WebhookEventHandler} instance.
     *
     * @param handlers list of all injected {@link WebhookEventHandler} components
     * @return an immutable lookup map of registered webhook handlers
     * @throws IllegalStateException if duplicate handlers are detected for the same provider and event type key
     */
    @Bean
    public Map<String, WebhookEventHandler> webhookHandlerMap(List<WebhookEventHandler> handlers) {
        return handlers.stream()
                .collect(Collectors.toMap(
                        h -> h.provider() + ":" + h.eventType(),
                        h -> h,
                        (existing, replacement) -> {
                            throw new IllegalStateException(
                                    String.format("Duplicate WebhookEventHandler detected for key [%s:%s]",
                                            existing.provider(), existing.eventType())
                            );
                        }
                ));
    }
}