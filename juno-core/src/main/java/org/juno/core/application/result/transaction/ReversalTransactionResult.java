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
package org.juno.core.application.result.transaction;

import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Application result container holding details of a completed transaction reversal.
 * <p>
 * Returned by the {@link org.juno.core.application.port.in.transaction.ReverseTransactionUseCase}
 * upon successful execution of a transaction reversal workflow.
 * </p>
 *
 * @param reversalTransactionId    the unique identifier of the newly created reversal transaction
 * @param originalTransactionId    the unique identifier of the original transaction being reversed
 * @param amount                   the monetary amount involved in the reversal
 * @param currency                 the ISO currency code of the transaction amount
 * @param type                     the type of the transaction (typically {@link TransactionType#REVERSAL})
 * @param status                   the current status of the reversal transaction
 * @param createdAt                the timestamp when the reversal transaction was created
 */
public record ReversalTransactionResult(
        UUID reversalTransactionId,
        UUID originalTransactionId,
        BigDecimal amount,
        String currency,
        TransactionType type,
        TransactionStatus status,
        Instant createdAt
) {}
