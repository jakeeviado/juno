/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.domain.exception.layers.domain;

import org.juno.core.domain.enums.http.ErrorCode;

public class EntityNotFoundException extends DomainException {
  public EntityNotFoundException() {
    super(ErrorCode.ENTITY_NOT_FOUND);
  }
}
