/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.auth.web;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;

/** Same envelope as core, so the web client handles every service the same way. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
    boolean success, String message, T data, ApiError error, String timestamp) {

  public static <T> ApiResponse<T> ok(T data, String message) {
    return new ApiResponse<>(true, message, data, null, Instant.now().toString());
  }

  public static <T> ApiResponse<T> error(String code, String message) {
    return new ApiResponse<>(
        false, null, null, new ApiError(code, message), Instant.now().toString());
  }
}
