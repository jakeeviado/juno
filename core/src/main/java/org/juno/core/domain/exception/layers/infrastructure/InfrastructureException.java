/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.exception.layers.infrastructure;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.AppException;
import org.juno.core.domain.exception.layers.application.ApplicationException;
import org.juno.core.domain.exception.layers.domain.DomainException;

/**
 * Base exception for failures originating in external systems or infrastructure.
 *
 * <p>Throw an {@code InfrastructureException} subclass when an operation fails due to a dependency
 * outside the application's control (the domain and use-case logic are correct, but the environment
 * is not cooperating)
 *
 * @see DomainException
 * @see ApplicationException
 */
public abstract class InfrastructureException extends AppException {
  protected InfrastructureException(ErrorCode code) {
    super(code);
  }
}
