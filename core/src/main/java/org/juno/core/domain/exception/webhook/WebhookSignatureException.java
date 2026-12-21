/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.core.domain.exception.webhook;

import org.juno.core.domain.enums.http.ErrorCode;
import org.juno.core.domain.exception.layers.infrastructure.InfrastructureException;

public class WebhookSignatureException extends InfrastructureException {

  public WebhookSignatureException() {
    super(ErrorCode.INVALID_WEBHOOK_SIGNATURE);
  }

  public WebhookSignatureException(Throwable cause) {
    super(ErrorCode.INVALID_WEBHOOK_SIGNATURE);
    initCause(cause);
  }
}
