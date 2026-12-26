/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.port.in.webhook.settlement;

import org.juno.core.application.command.webhook.PaymentSuccessCommand;

/**
 * Input port interface for handling successful payment settlement notifications.
 *
 * <p>Executes post-payment workflows like finalizing pending deposits, updating statuses to {@code
 * COMPLETED}, and recording offsetting ledger entries.
 */
public interface PaymentSuccessUseCase {

  /**
   * Handles a successful payment webhook notification.
   *
   * @param command the payment success command payload.
   */
  void handleSuccessfulPayment(PaymentSuccessCommand command);
}
