package org.watchdogs.juno.application.usecase.transaction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.watchdogs.juno.application.command.ledger.WriteLedgerEntriesCommand;
import org.watchdogs.juno.application.command.transaction.TransferCommand;
import org.watchdogs.juno.domain.entity.transaction.Transaction;
import org.watchdogs.juno.domain.enums.transaction.TransactionStatus;
import org.watchdogs.juno.domain.enums.transaction.TransactionType;
import org.watchdogs.juno.domain.event.transaction.PaymentCompletedEvent;
import org.watchdogs.juno.domain.port.ledger.LedgerRepository;
import org.watchdogs.juno.domain.port.transaction.TransactionRepository;
import org.watchdogs.juno.domain.service.ledger.WriteLedgerEntriesService;
import org.watchdogs.juno.domain.service.transaction.TransferService;
import org.watchdogs.juno.domain.validator.transaction.TransactionValidator;
import org.watchdogs.juno.infrastructure.messaging.PaymentEventPublisher;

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

		validator.validateSufficientFunds(command.sourceWalletId(), sourceBalance, command.amount());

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
