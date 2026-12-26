/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.port.in.webhook.settlement;

import org.juno.core.application.command.webhook.RefundCommand;

/**
 * Input port interface for processing settlement refund events.
 *
 * <p>Executes business operations in response to gateway refund notifications, such as adjusting
 * balances or recording reversals.
 */
public interface RefundUseCase {

  /**
   * Handles an incoming refund event.
   *
   * @param command the refund command payload.
   */
  void handleRefund(RefundCommand command);
}
