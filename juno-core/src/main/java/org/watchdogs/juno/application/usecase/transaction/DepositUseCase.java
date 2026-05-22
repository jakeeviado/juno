package org.watchdogs.juno.application.usecase.transaction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.watchdogs.juno.application.command.transaction.DepositCommand;
import org.watchdogs.juno.domain.entity.transaction.Transaction;
import org.watchdogs.juno.domain.enums.transaction.TransactionStatus;
import org.watchdogs.juno.domain.enums.transaction.TransactionType;
import org.watchdogs.juno.domain.port.gateway.PaymentGatewayClient;
import org.watchdogs.juno.domain.port.transaction.TransactionRepository;
import org.watchdogs.juno.domain.service.transaction.DepositService;
import org.watchdogs.juno.domain.validator.transaction.TransactionValidator;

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

	/**
	 * {@inheritDoc}
	 */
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
