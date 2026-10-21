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
package org.juno.core.infrastructure.web;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.stream.Collectors;
import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.AppException;
import org.juno.core.infrastructure.web.common.ApiError;
import org.juno.core.infrastructure.web.common.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  /** Catches all known AppException subclasses */
  @ExceptionHandler(AppException.class)
  public ResponseEntity<ApiResponse<?>> handleAppException(
      AppException ex, HttpServletRequest request) {
    ApiError error = new ApiError(ex.getCode(), ex.getMessage(), null);
    return ResponseEntity.status(ex.getCode().getStatus())
        .body(ApiResponse.error(error, request.getRequestURI()));
  }

  /** Catches validation errors */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiResponse<?>> handleValidation(
      MethodArgumentNotValidException ex, HttpServletRequest request) {
    Map<String, String> details =
        ex.getBindingResult().getFieldErrors().stream()
            .collect(
                Collectors.toMap(
                    FieldError::getField,
                    fe ->
                        fe.getDefaultMessage() == null ? "Invalid value" : fe.getDefaultMessage()));
    ApiError error = new ApiError(ErrorCode.VALIDATION_FAILED, "Invalid request", details);
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ApiResponse.error(error, request.getRequestURI()));
  }

  /** Catches everything else (logs full stack trace) */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponse<?>> handleUnexpected(Exception ex, HttpServletRequest request) {
    log.error("Unexpected error at {}: {}", request.getRequestURI(), ex.getMessage(), ex);
    ApiError error = new ApiError(ErrorCode.INTERNAL_ERROR, "An unexpected error occurred", null);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(ApiResponse.error(error, request.getRequestURI()));
  }
}
