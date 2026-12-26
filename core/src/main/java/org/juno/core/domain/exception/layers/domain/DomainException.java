/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.exception.layers.domain;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.AppException;
import org.juno.core.domain.exception.layers.application.ApplicationException;
import org.juno.core.domain.exception.layers.infrastructure.InfrastructureException;

/**
 * Base exception for violations of domain business rules.
 *
 * <p>Throw a {@code DomainException} subclass when a domain entity, value object, or domain service
 * determines that an operation is invalid according to business rules, regardless of who called it
 * or through which interface.
 *
 * @see ApplicationException
 * @see InfrastructureException
 */
public abstract class DomainException extends AppException {
  protected DomainException(ErrorCode code) {
    super(code);
  }
}
