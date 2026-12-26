/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.web.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import org.juno.core.infrastructure.web.filter.TraceIdContext;
import org.slf4j.MDC;

/**
 * Generic HTTP response wrapper for all Juno API controller endpoints.
 *
 * <p>This class provides a consistent response envelope across the entire API so that clients
 * always receive the same top-level structure regardless of the endpoint or data type returned
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
    boolean success,
    String message,
    T data,
    ApiError error,
    String timestamp,
    String path,
    String traceId) {

  /** Creates a successful response with no message */
  public static <T> ApiResponse<T> ok(T data) {
    return new ApiResponse<>(true, null, data, null, now(), null, null);
  }

  /** Creates a successful response with an accompanying message */
  public static <T> ApiResponse<T> ok(T data, String message) {
    return new ApiResponse<>(true, message, data, null, now(), null, null);
  }

  /** Creates an error response */
  public static <T> ApiResponse<T> error(ApiError error, String path) {
    return new ApiResponse<>(
        false, null, null, error, now(), path, MDC.get(TraceIdContext.TRACE_ID_KEY));
  }

  /**
   * @return the current UTC timestamp in ISO-8601 format
   */
  private static String now() {
    return Instant.now().toString();
  }
}
