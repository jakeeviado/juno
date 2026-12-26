/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.auth.service;

public class InvalidTokenException extends RuntimeException {

  public InvalidTokenException() {
    super("Invalid or expired token");
  }
}
