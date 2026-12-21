/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.auth.service;

public class UsernameTakenException extends RuntimeException {

  public UsernameTakenException() {
    super("Username is already taken");
  }
}
