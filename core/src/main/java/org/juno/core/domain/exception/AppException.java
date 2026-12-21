/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.core.domain.exception;

import lombok.Getter;
import org.juno.core.domain.enums.http.ErrorCode;

/**
 * Base class for all application-defined exceptions across the domain, application, and
 * infrastructure layers.
 */
@Getter
public abstract class AppException extends RuntimeException {
  private final ErrorCode code;

  protected AppException(ErrorCode code) {
    super(code.getDefaultMessage());
    this.code = code;
  }
}
