/*
 * Juno Core - Payment & Wallet Engine
 * Copyright (C) 2026 Jake Viado (oomkilled)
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
package org.juno.core.domain.event.transaction;

import org.juno.core.domain.entity.transaction.Transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Kafka message published after a transfer has been successfully completed.
 */
public record PaymentCompletedEvent(
	   UUID       transactionId,
	   UUID       sourceWalletId,
	   UUID       targetWalletId,
	   BigDecimal amount,
	   String     currency,
	   Instant    occurredAt
) {
	public static PaymentCompletedEvent of(Transaction transaction) {
		return new PaymentCompletedEvent(
			   transaction.getId(),
			   transaction.getWalletId(),
			   transaction.getTargetWalletId(),
			   transaction.getAmount(),
			   transaction.getCurrency(),
			   Instant.now()
		);
	}
}