package org.juno.core.infrastructure.web.dto.transaction;

import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponseDTO(
	   UUID id,
	   String idempotencyKey,
	   UUID walletId,
	   UUID targetWalletId,
	   TransactionType type,
	   TransactionStatus status,
	   String gatewayReference,
	   BigDecimal amount,
	   String currency,
	   Instant createdAt)
{
	public static TransactionResponseDTO from(Transaction transaction) {
		return new TransactionResponseDTO(
			    transaction.getId(),
			    transaction.getIdempotencyKey(),
			    transaction.getWalletId(),
			    transaction.getTargetWalletId(),
			    transaction.getType(),
			    transaction.getStatus(),
				transaction.getGatewayReference(),
			    transaction.getAmount(),
			    transaction.getCurrency(),
			    transaction.getCreatedAt()
		);
	}
}