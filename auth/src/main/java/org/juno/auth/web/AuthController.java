/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.auth.web;

import jakarta.validation.Valid;
import org.juno.auth.service.AuthService;
import org.juno.auth.user.User;
import org.juno.auth.web.AuthDtos.LoginRequest;
import org.juno.auth.web.AuthDtos.RefreshRequest;
import org.juno.auth.web.AuthDtos.RegisterRequest;
import org.juno.auth.web.AuthDtos.RegisterResponse;
import org.juno.auth.web.AuthDtos.TokenResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public auth endpoints. The gateway lets {@code /api/v1/auth/**} through without a token and
 * rate-limits it per client IP.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/register")
  public ResponseEntity<ApiResponse<RegisterResponse>> register(
      @Valid @RequestBody RegisterRequest request) {
    User user = authService.register(request.username(), request.password());
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(
            ApiResponse.ok(
                new RegisterResponse(user.getId(), user.getUsername()), "Registered successfully"));
  }

  @PostMapping("/login")
  public ResponseEntity<ApiResponse<TokenResponse>> login(
      @Valid @RequestBody LoginRequest request) {
    var pair = authService.login(request.username(), request.password());
    return ResponseEntity.ok(ApiResponse.ok(TokenResponse.from(pair), "Login successful"));
  }

  @PostMapping("/refresh")
  public ResponseEntity<ApiResponse<TokenResponse>> refresh(
      @Valid @RequestBody RefreshRequest request) {
    var pair = authService.refresh(request.refreshToken());
    return ResponseEntity.ok(ApiResponse.ok(TokenResponse.from(pair), "Token refreshed"));
  }

  @PostMapping("/logout")
  public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest request) {
    authService.logout(request.refreshToken());
    return ResponseEntity.noContent().build();
  }
}
