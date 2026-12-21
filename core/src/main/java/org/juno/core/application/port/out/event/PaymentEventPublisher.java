/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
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
