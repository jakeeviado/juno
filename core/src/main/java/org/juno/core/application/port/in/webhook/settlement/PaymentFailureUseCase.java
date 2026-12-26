/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.port.in.webhook.settlement;

import org.juno.core.application.command.webhook.PaymentFailureCommand;

/**
 * Input port interface for handling failed payment settlement events.
 *
 * <p>Updates internal transaction statuses to {@code FAILED}, releases reserved resources, and
 * records failure reason codes.
 */
public interface PaymentFailureUseCase {

  /**
   * Handles a failed payment webhook notification.
   *
   * @param command the payment failure command payload.
   */
  void handleFailure(PaymentFailureCommand command);
}
