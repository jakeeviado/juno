/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.port.in.transaction;

import java.util.UUID;
import org.juno.core.domain.entity.transaction.Transaction;

/** Input port interface for retrieving transaction details. */
public interface RetrieveTransactionUseCase {

  /**
   * Retrieves transaction details by its unique identifier.
   *
   * @param transactionId unique transaction identifier.
   * @return the matching {@link Transaction}.
   */
  Transaction getTransactionDetails(UUID transactionId);
}
