/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.auth.web;

import org.juno.auth.service.InvalidCredentialsException;
import org.juno.auth.service.InvalidTokenException;
import org.juno.auth.service.UsernameTakenException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(InvalidCredentialsException.class)
  ResponseEntity<ApiResponse<Void>> invalidCredentials(InvalidCredentialsException e) {
    return respond(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", e.getMessage());
  }

  @ExceptionHandler(InvalidTokenException.class)
  ResponseEntity<ApiResponse<Void>> invalidToken(InvalidTokenException e) {
    return respond(HttpStatus.UNAUTHORIZED, "INVALID_TOKEN", e.getMessage());
  }

  @ExceptionHandler(UsernameTakenException.class)
  ResponseEntity<ApiResponse<Void>> usernameTaken(UsernameTakenException e) {
    return respond(HttpStatus.CONFLICT, "USERNAME_TAKEN", e.getMessage());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<ApiResponse<Void>> validation(MethodArgumentNotValidException e) {
    String message =
        e.getBindingResult().getFieldErrors().stream()
            .findFirst()
            .map(f -> f.getDefaultMessage())
            .orElse("Invalid request");
    return respond(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", message);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  ResponseEntity<ApiResponse<Void>> unreadable(HttpMessageNotReadableException e) {
    return respond(HttpStatus.BAD_REQUEST, "MALFORMED_REQUEST", "Malformed request body");
  }

  private static ResponseEntity<ApiResponse<Void>> respond(
      HttpStatus status, String code, String message) {
    return ResponseEntity.status(status).body(ApiResponse.error(code, message));
  }
}
