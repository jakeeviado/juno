/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.web.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.jspecify.annotations.NonNull;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Assigns a unique trace ID to every incoming request and stores it in {@link MDC} for the duration
 * of that request.
 *
 * <p>The trace ID is used to correlate log entries with the {@code traceId} field returned in
 * {@code ApiResponse} error envelopes, allowing a client-reported error to be matched back to the
 * corresponding server-side logs.
 *
 * <p>Runs with {@link Ordered#HIGHEST_PRECEDENCE} so the trace ID is available to all downstream
 * filters, interceptors, and controller logic. The MDC entry is cleared in a {@code finally} block
 * to prevent it from leaking into subsequent requests on a reused thread.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {

  @Override
  protected void doFilterInternal(
      @NonNull HttpServletRequest request, @NonNull HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    try {
      MDC.put(TraceIdContext.TRACE_ID_KEY, UUID.randomUUID().toString());
      chain.doFilter(request, response);
    } finally {
      MDC.clear();
    }
  }
}
