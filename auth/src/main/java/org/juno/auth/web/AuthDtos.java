/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.auth.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import org.juno.auth.token.TokenPair;

public final class AuthDtos {

  private AuthDtos() {}

  public record RegisterRequest(
      @NotBlank
          @Pattern(
              regexp = "^[A-Za-z0-9_]{3,30}$",
              message = "Username must be 3-30 letters, digits or underscores")
          String username,
      // 72 is BCrypt's input limit; longer passwords would be silently truncated
      @NotBlank @Size(min = 8, max = 72, message = "Password must be 8-72 characters")
          String password) {}

  public record LoginRequest(@NotBlank String username, @NotBlank String password) {}

  public record RefreshRequest(@NotBlank String refreshToken) {}

  public record RegisterResponse(UUID id, String username) {}

  public record TokenResponse(String accessToken, String refreshToken) {
    static TokenResponse from(TokenPair pair) {
      return new TokenResponse(pair.accessToken(), pair.refreshToken());
    }
  }
}
