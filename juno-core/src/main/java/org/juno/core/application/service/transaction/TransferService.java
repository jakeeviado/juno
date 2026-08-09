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
import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.transaction.TransferCommand;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.event.transaction.PaymentCompletedEvent;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.application.port.in.transaction.TransferUseCase;
import org.juno.core.domain.validator.transaction.TransactionValidator;
import org.juno.core.infrastructure.messaging.PaymentEventPublisher;

import java.math.BigDecimal;

/**
 * Application Service responsible for executing peer-to-peer wallet transfer operations.
 * <p>
 * Implements the {@link TransferUseCase} contract to coordinate the end-to-end atomic transfer
 * of funds between two wallets.
 * </p>
 *
 * <p><b>Execution Workflow:</b></p>
 * <ol>
 *   <li>Validates transfer preconditions (idempotency, distinct wallets, currency matching, wallet activity statuses) via {@link TransactionValidator}.</li>
 *   <li>Computes current real-time ledger balances and verifies source wallet balance sufficiency.</li>
 *   <li>Persists an initial {@link Transaction} in {@link TransactionStatus#PENDING} status.</li>
 *   <li>Executes double-entry bookkeeping by calling {@link WriteLedgerEntriesUseCase}.</li>
 *   <li>Transitions transaction status to completed, saves updated record, and publishes a {@link PaymentCompletedEvent}.</li>
 * </ol>
 *
 * @see TransferUseCase
 * @see TransferCommand
 * @see WriteLedgerEntriesUseCase
 * @see PaymentEventPublisher
 */
@Service
public class TransferService implements TransferUseCase {

	private final TransactionRepository     transactionRepository;
	private final LedgerRepository          ledgerRepository;
	private final WriteLedgerEntriesUseCase writeLedgerEntriesUseCase;
	private final TransactionValidator      validator;
	private final PaymentEventPublisher     eventPublisher;

	public TransferService(TransactionRepository transactionRepository, LedgerRepository ledgerRepository,
	                       WriteLedgerEntriesUseCase writeLedgerEntriesUseCase, TransactionValidator validator,
	                       PaymentEventPublisher     eventPublisher)
	{
		this.transactionRepository     = transactionRepository;
		this.ledgerRepository          = ledgerRepository;
		this.writeLedgerEntriesUseCase = writeLedgerEntriesUseCase;
		this.validator                 = validator;
		this.eventPublisher            = eventPublisher;
	}

	@Override
	@Transactional
	public Transaction transfer(TransferCommand command) {
		validator.validateIdempotencyKey(command.idempotencyKey());
		validator.validateNotSameWallet(command.sourceWalletId(), command.targetWalletId());
		validator.validateCurrencyMatch(command.sourceWalletId(), command.targetWalletId());
		validator.validateWalletActive(command.sourceWalletId());
		validator.validateWalletActive(command.targetWalletId());

		BigDecimal sourceBalance = ledgerRepository.computeBalanceByWalletId(command.sourceWalletId());
		BigDecimal destBalance   = ledgerRepository.computeBalanceByWalletId(command.targetWalletId());

		validator.validateSufficientFunds(sourceBalance, command.amount());

		Transaction transaction = transactionRepository.save(
			   Transaction.builder()
					 .idempotencyKey(command.idempotencyKey())
					 .walletId(command.sourceWalletId())
					 .targetWalletId(command.targetWalletId())
					 .type(TransactionType.TRANSFER)
					 .status(TransactionStatus.PENDING)
					 .amount(command.amount())
					 .currency(command.currency())
					 .build()
		);

		writeLedgerEntriesUseCase.execute(new WriteLedgerEntriesCommand(
			   transaction.getId(),
			   command.sourceWalletId(),
			   command.targetWalletId(),
			   command.amount(),
			   command.currency(),
			   sourceBalance,
			   destBalance
		));

		transaction.complete();
		Transaction completed = transactionRepository.save(transaction);
		eventPublisher.publishPaymentCompleted(PaymentCompletedEvent.of(completed));
		return completed;
	}
}
