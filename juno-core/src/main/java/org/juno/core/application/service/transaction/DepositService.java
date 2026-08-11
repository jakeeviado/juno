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

import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.port.in.fee.FeeCalculationUseCase;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.domain.event.transaction.PaymentCompletedEvent;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.juno.core.application.command.transaction.DepositCommand;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.port.client.gateway.PaymentGatewayClient;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.application.port.in.transaction.DepositUseCase;
import org.juno.core.domain.validator.transaction.TransactionValidator;

import java.math.BigDecimal;

/**
 * Application Service responsible for initiating wallet deposit transactions.
 * <p>
 * Implements the {@link DepositUseCase} contract to manage the initial lifecycle phase
 * of a wallet deposit.
 * </p>
 *
 * <p><b>Execution Workflow:</b></p>
 * <ol>
 *   <li>Validates idempotency keys, target wallet activity status, and deposit amount limits via {@link TransactionValidator}.</li>
 *   <li>Creates a payment intent with the external payment provider using the outbound {@link PaymentGatewayClient} port.</li>
 *   <li>Persists an initial {@link Transaction} entity in {@link TransactionStatus#INITIATED} state with the external gateway reference.</li>
 * </ol>
 *
 * @see DepositUseCase
 * @see DepositCommand
 * @see PaymentGatewayClient
 * @see TransactionRepository
 */
@Service
public class DepositService implements DepositUseCase {

	private final TransactionRepository 	transactionRepository;
	private final LedgerRepository 			ledgerRepository;
	private final PaymentGatewayClient  	paymentGatewayClient;
	private final FeeCalculationUseCase 	feeCalculationUseCase;
	private final WriteLedgerEntriesUseCase writeLedgerEntriesUseCase;
	private final TransactionValidator  	validator;

	public DepositService(TransactionRepository transactionRepository, LedgerRepository ledgerRepository,
                          PaymentGatewayClient paymentGatewayClient, FeeCalculationUseCase feeCalculationUseCase, WriteLedgerEntriesUseCase writeLedgerEntriesUseCase,
                          TransactionValidator transactionValidator)
	{
        this.transactionRepository = transactionRepository;
        this.ledgerRepository = ledgerRepository;
        this.paymentGatewayClient = paymentGatewayClient;
        this.feeCalculationUseCase = feeCalculationUseCase;
        this.writeLedgerEntriesUseCase = writeLedgerEntriesUseCase;
        this.validator = transactionValidator;
	}

	@Override
	@Transactional
	public Transaction deposit(DepositCommand depositCommand)
	{
		validator.validateIdempotencyKey(depositCommand.idempotencyKey());
		validator.validateWalletActive(depositCommand.walletId());
		validator.validatePositiveAmount(depositCommand.amount());

		BigDecimal feeAmount = feeCalculationUseCase.calculateFee(
				depositCommand.gateway(),
				TransactionType.DEPOSIT,
				depositCommand.amount()
		);

//		String gatewayRef = paymentGatewayClient.createPaymentIntent(
//				depositCommand.amount(),
//				depositCommand.currency(),
//				depositCommand.gateway(),
//				depositCommand.source()
//		);

		Transaction transaction = transactionRepository.save(
				Transaction.builder()
						.idempotencyKey(depositCommand.idempotencyKey())
						.walletId(depositCommand.walletId())
						.type(TransactionType.DEPOSIT)
						.status(TransactionStatus.INITIATED)
						.amount(depositCommand.amount())
						.currency(depositCommand.currency())
//						.gatewayReference(gatewayRef)
						.build()
		);

		BigDecimal sourceBalance = ledgerRepository.computeBalanceByWalletId(depositCommand.walletId());
		BigDecimal destBalance   = ledgerRepository.computeBalanceByWalletId(depositCommand.walletId());

		writeLedgerEntriesUseCase.execute(new WriteLedgerEntriesCommand(
				transaction.getId(),
				depositCommand.walletId(),
				depositCommand.walletId(),
				depositCommand.amount(),
				depositCommand.currency(),
				sourceBalance,
				destBalance
		));

		transaction.complete();
		Transaction completed = transactionRepository.save(transaction);
		return completed;
	}
}
