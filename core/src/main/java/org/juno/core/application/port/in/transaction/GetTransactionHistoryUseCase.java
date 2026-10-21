/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.juno.core.application.port.in.transaction;

import org.juno.core.domain.common.PagedResult;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.infrastructure.web.dto.transaction.request.TransactionFilterQuery;

/** Input port interface for retrieving paginated transaction history. */
public interface GetTransactionHistoryUseCase {

  /**
   * Retrieves a paginated list of transactions matching the specified filter criteria.
   *
   * @param query transaction filter and pagination query parameters.
   * @return a {@link PagedResult} containing the matching transactions.
   */
  PagedResult<Transaction> getTransactionHistory(TransactionFilterQuery query);
}
