/*
 * Juno Core: Digital Wallet and Payment Microservice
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
