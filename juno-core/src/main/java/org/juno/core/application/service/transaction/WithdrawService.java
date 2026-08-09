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
package org.juno.core.application.service.transaction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.application.port.in.transaction.WithdrawUseCase;
import org.juno.core.domain.validator.transaction.TransactionValidator;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Application Service responsible for initiating wallet withdrawal operations.
 * <p>
 * Implements the {@link WithdrawUseCase} contract to register and initiate external fund payout
 * requests from a specified wallet.
 * </p>
 *
 * <p><b>Execution Workflow:</b></p>
 * <ol>
 *   <li>Validates input idempotency constraints using {@link TransactionValidator}.</li>
 *   <li>Persists an initial {@link Transaction} record configured as {@link TransactionType#WITHDRAWAL} in {@link TransactionStatus#PENDING} status.</li>
 * </ol>
 *
 * @see WithdrawUseCase
 * @see TransactionRepository
 * @see TransactionValidator
 */
@Service
public class WithdrawService implements WithdrawUseCase {

	private final TransactionRepository transactionRepository;
	private final TransactionValidator validator;

	public WithdrawService(TransactionRepository transactionRepository, TransactionValidator transactionValidator) {
		this.transactionRepository = transactionRepository;
		this.validator = transactionValidator;
	}

	@Override
	@Transactional
	public Transaction withdraw(
		   UUID       walletId,
		   BigDecimal amount,
		   String     currency,
		   String     idempotencyKey)
	{
		validator.validateIdempotencyKey(idempotencyKey);

		return transactionRepository.save(
			   Transaction.builder()
				      .idempotencyKey(idempotencyKey)
					 .walletId(walletId)
					 .type(TransactionType.WITHDRAWAL)
					 .status(TransactionStatus.PENDING)
					 .amount(amount)
					 .currency(currency)
					 .build()
		);
	}
}
