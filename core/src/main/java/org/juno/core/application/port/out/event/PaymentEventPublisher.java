/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.port.out.event;

import org.juno.core.domain.event.transaction.PaymentCompletedEvent;

/** Output port for announcing payment events to the rest of the system. */
public interface PaymentEventPublisher {

  /**
   * Announces that a payment completed. When called inside a transaction, the event must only be
   * delivered if that transaction commits, so consumers never hear about a rolled-back payment.
   *
   * @param event the completed payment
   */
  void publishPaymentCompleted(PaymentCompletedEvent event);
}
