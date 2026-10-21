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
