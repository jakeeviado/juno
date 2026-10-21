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

import org.juno.core.application.command.transaction.ReverseTransactionCommand;
import org.juno.core.application.result.transaction.ReversalTransactionResult;

/**
 * Input port interface for reversing a completed transaction.
 *
 * <p>Undoes the economic effect of a previous transaction by creating an opposing transaction and
 * recording offsetting ledger entries.
 */
public interface ReverseTransactionUseCase {

  /**
   * Reverses a completed transaction.
   *
   * @param reverseTransactionCommand reverse transaction command payload.
   * @return the reversal transaction result.
   */
  ReversalTransactionResult reverse(ReverseTransactionCommand reverseTransactionCommand);
}
