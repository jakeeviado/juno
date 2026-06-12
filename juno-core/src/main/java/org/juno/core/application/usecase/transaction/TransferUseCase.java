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
import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.transaction.TransferCommand;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.event.transaction.PaymentCompletedEvent;
import org.juno.core.domain.port.ledger.LedgerRepository;
import org.juno.core.domain.port.transaction.TransactionRepository;
import org.juno.core.domain.service.ledger.WriteLedgerEntriesService;
import org.juno.core.domain.service.transaction.TransferService;
import org.juno.core.domain.validator.transaction.TransactionValidator;
import org.juno.core.infrastructure.messaging.PaymentEventPublisher;

import java.math.BigDecimal;

@Service
public class TransferUseCase implements TransferService {

	private final TransactionRepository     transactionRepository;
	private final LedgerRepository          ledgerRepository;
	private final WriteLedgerEntriesService writeLedgerEntriesService;
	private final TransactionValidator      validator;
	private final PaymentEventPublisher     eventPublisher;

	public TransferUseCase(TransactionRepository transactionRepository, LedgerRepository ledgerRepository,
	                       WriteLedgerEntriesService writeLedgerEntriesService, TransactionValidator validator,
	                       PaymentEventPublisher     eventPublisher)
	{
		this.transactionRepository     = transactionRepository;
		this.ledgerRepository          = ledgerRepository;
		this.writeLedgerEntriesService = writeLedgerEntriesService;
		this.validator                 = validator;
		this.eventPublisher            = eventPublisher;
	}

	/** {@inheritDoc} */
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

		writeLedgerEntriesService.execute(new WriteLedgerEntriesCommand(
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
