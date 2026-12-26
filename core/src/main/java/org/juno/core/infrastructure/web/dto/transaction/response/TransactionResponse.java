/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.web.dto.transaction.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;

public record TransactionResponse(
    UUID id,
    String idempotencyKey,
    UUID walletId,
    UUID targetWalletId,
    TransactionType type,
    TransactionStatus status,
    String gatewayReference,
    BigDecimal amount,
    String currency,
    Instant createdAt) {
  public static TransactionResponse from(Transaction transaction) {
    return new TransactionResponse(
        transaction.getId(),
        transaction.getIdempotencyKey(),
        transaction.getWalletId(),
        transaction.getTargetWalletId(),
        transaction.getType(),
        transaction.getStatus(),
        transaction.getGatewayReference(),
        transaction.getAmount(),
        transaction.getCurrency(),
        transaction.getCreatedAt());
  }
}
