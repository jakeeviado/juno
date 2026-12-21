/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.core.domain.exception.layers.domain;

import org.juno.core.domain.enums.http.ErrorCode;

public class EntityNotFoundException extends DomainException {
  public EntityNotFoundException() {
    super(ErrorCode.ENTITY_NOT_FOUND);
  }
}
