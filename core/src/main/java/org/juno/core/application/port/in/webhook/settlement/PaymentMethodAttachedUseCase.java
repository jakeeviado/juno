/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.port.in.webhook.settlement;

import org.juno.core.application.command.webhook.PaymentMethodAttachedCommand;

/**
 * Input port interface for processing payment method attachment notifications.
 *
 * <p>Handles events triggered when a customer successfully links a payment source to their account
 * or payment intent on the gateway.
 */
public interface PaymentMethodAttachedUseCase {

  /**
   * Handles a payment method attached notification.
   *
   * @param command the payment method attached command payload.
   */
  void handlePaymentMethodAttached(PaymentMethodAttachedCommand command);
}
