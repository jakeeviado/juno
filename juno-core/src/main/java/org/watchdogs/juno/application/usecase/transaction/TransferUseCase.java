package org.watchdogs.juno.application.usecase.transaction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.watchdogs.juno.domain.entity.transaction.Transaction;
import org.watchdogs.juno.domain.enums.transaction.TransactionStatus;
import org.watchdogs.juno.domain.enums.transaction.TransactionType;
import org.watchdogs.juno.domain.port.transaction.TransactionRepository;
import org.watchdogs.juno.domain.service.transaction.TransferService;
import org.watchdogs.juno.domain.validator.transaction.TransactionValidator;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class TransferUseCase implements TransferService {

	private final TransactionRepository transactionRepository;
	private final TransactionValidator validator;

	public TransferUseCase(TransactionRepository transactionRepository, TransactionValidator transactionValidator) {
		this.transactionRepository = transactionRepository;
		this.validator = transactionValidator;
	}

	@Override
	@Transactional
	public Transaction transfer(
		   UUID       sourceWalletId,
		   UUID       targetWalletId,
		   BigDecimal amount,
		   String     currency,
		   String     idempotencyKey)
	{
		validator.validateIdempotencyKey(idempotencyKey);

		return transactionRepository.save(
			   Transaction.builder()
				      .idempotencyKey(idempotencyKey)
				      .walletId(sourceWalletId)
				      .targetWalletId(targetWalletId)
				      .type(TransactionType.TRANSFER)
				      .status(TransactionStatus.PENDING)
				      .amount(amount)
				      .currency(currency)
				      .build()
		);
	}
}
