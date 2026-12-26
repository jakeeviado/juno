/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.port.in.transaction;

import org.juno.core.domain.common.PagedResult;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.model.TransactionFilter;

/** Input port interface for retrieving paginated transaction history. */
public interface GetTransactionHistoryUseCase {

  /**
   * Retrieves a paginated list of transactions matching the specified filter criteria.
   *
   * @param query transaction filter and pagination query parameters.
   * @return a {@link PagedResult} containing the matching transactions.
   */
  PagedResult<Transaction> getTransactionHistory(TransactionFilter query);
}
