/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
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
