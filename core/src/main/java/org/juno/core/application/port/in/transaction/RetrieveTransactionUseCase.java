/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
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
