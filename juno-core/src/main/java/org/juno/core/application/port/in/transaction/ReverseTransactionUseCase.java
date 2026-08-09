/*
 * Juno Core - Payment & Wallet Engine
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
 * Inbound port defining the use case for executing a transaction reversal.
 * <p>
 * Reversal undoes the economic effect of a previously completed transaction
 * by creating an opposing reversal transaction and issuing corresponding
 * double-entry ledger records.
 * </p>
 */
public interface ReverseTransactionUseCase {

    /**
     * Reverses a completed transaction.
     *
     * @param reverseTransactionCommand command containing the unique identifier of the transaction to reverse
     * @return the result detailing the created reversal transaction
     */
    ReversalTransactionResult reverse(ReverseTransactionCommand reverseTransactionCommand);
}
