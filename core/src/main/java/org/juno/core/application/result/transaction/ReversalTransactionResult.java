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
package org.juno.core.application.result.transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;

/**
 * Application result container holding details of a completed transaction reversal.
 *
 * @param reversalTransactionId unique identifier of the newly created reversal transaction.
 * @param originalTransactionId unique identifier of the original transaction being reversed.
 * @param amount monetary amount involved in the reversal.
 * @param currency ISO currency code.
 * @param type transaction type (typically {@link TransactionType#REVERSAL}).
 * @param status current status of the reversal transaction.
 * @param createdAt timestamp when the reversal was created.
 */
public record ReversalTransactionResult(
    UUID reversalTransactionId,
    UUID originalTransactionId,
    BigDecimal amount,
    String currency,
    TransactionType type,
    TransactionStatus status,
    Instant createdAt) {}
