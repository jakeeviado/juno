package org.juno.core.application.usecase.transaction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.port.transaction.TransactionRepository;
import org.juno.core.domain.service.transaction.WithdrawService;
import org.juno.core.domain.validator.transaction.TransactionValidator;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class WithdrawUseCase implements WithdrawService {

	private final TransactionRepository transactionRepository;
	private final TransactionValidator validator;

	public WithdrawUseCase(TransactionRepository transactionRepository, TransactionValidator transactionValidator) {
		this.transactionRepository = transactionRepository;
		this.validator = transactionValidator;
	}

	/** {@inheritDoc} */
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
