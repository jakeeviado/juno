/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.exception.layers.domain;

import org.juno.core.domain.enums.http.ErrorCode;

public class EntityNotFoundException extends DomainException {
  public EntityNotFoundException() {
    super(ErrorCode.ENTITY_NOT_FOUND);
  }
}
