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
package org.juno.core.application.usecase.transaction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.juno.core.application.command.transaction.DepositCommand;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.port.gateway.PaymentGatewayClient;
import org.juno.core.domain.port.transaction.TransactionRepository;
import org.juno.core.domain.service.transaction.DepositService;
import org.juno.core.domain.validator.transaction.TransactionValidator;

@Service
public class DepositUseCase implements DepositService {

	private final TransactionRepository transactionRepository;
	private final PaymentGatewayClient  paymentGatewayClient;
	private final TransactionValidator  validator;

	public DepositUseCase(TransactionRepository transactionRepository,
						  PaymentGatewayClient paymentGatewayClient,
						  TransactionValidator transactionValidator)
	{
        this.transactionRepository = transactionRepository;
        this.paymentGatewayClient = paymentGatewayClient;
        this.validator = transactionValidator;
	}

	/** {@inheritDoc} */
	@Override
	@Transactional
	public Transaction deposit(DepositCommand depositCommand)
	{
		validator.validateIdempotencyKey(depositCommand.idempotencyKey());
		validator.validateWalletActive(depositCommand.walletId());
		validator.validatePositiveAmount(depositCommand.amount());

		String gatewayRef = paymentGatewayClient.createPaymentIntent(
				depositCommand.amount(),
				depositCommand.currency(),
				depositCommand.source()
		);

		return transactionRepository.save(
				Transaction.builder()
						.idempotencyKey(depositCommand.idempotencyKey())
						.walletId(depositCommand.walletId())
						.type(TransactionType.DEPOSIT)
						.status(TransactionStatus.INITIATED)
						.amount(depositCommand.amount())
						.currency(depositCommand.currency())
						.gatewayReference(gatewayRef)
						.build()
		);
	}
}
