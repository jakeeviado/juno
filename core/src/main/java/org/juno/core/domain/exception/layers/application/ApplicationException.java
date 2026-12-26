/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.exception.layers.application;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.AppException;
import org.juno.core.domain.exception.layers.domain.DomainException;
import org.juno.core.domain.exception.layers.infrastructure.InfrastructureException;

/**
 * Base exception for failures at the application / use-case layer.
 *
 * <p>Throw an {@code ApplicationException} subclass when the use-case orchestration (not the domain
 * model) determines that a request cannot proceed.
 *
 * @see DomainException
 * @see InfrastructureException
 */
public abstract class ApplicationException extends AppException {
  protected ApplicationException(ErrorCode code) {
    super(code);
  }
}
