/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.auth.service;

public class InvalidTokenException extends RuntimeException {

  public InvalidTokenException() {
    super("Invalid or expired token");
  }
}
