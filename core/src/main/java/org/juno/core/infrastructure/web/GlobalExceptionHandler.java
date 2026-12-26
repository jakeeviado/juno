/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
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
import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.DataIntegrityViolationException;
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

  /**
   * Two requests with the same idempotency key raced and the database's unique constraint let only
   * one through. The loser gets 409 and can retry, which then replays the winner's result. Any
   * other integrity violation is unexpected and handled like any other server error.
   */
  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ApiResponse<?>> handleDataIntegrity(
      DataIntegrityViolationException ex, HttpServletRequest request) {
    String cause = NestedExceptionUtils.getMostSpecificCause(ex).getMessage();
    if (cause != null && cause.contains("idempotency_key")) {
      ErrorCode code = ErrorCode.REQUEST_IN_PROGRESS;
      ApiError error = new ApiError(code, code.getDefaultMessage(), null);
      return ResponseEntity.status(code.getStatus())
          .body(ApiResponse.error(error, request.getRequestURI()));
    }
    return handleUnexpected(ex, request);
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
