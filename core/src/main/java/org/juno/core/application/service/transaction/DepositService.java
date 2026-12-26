/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.transaction;

import java.math.BigDecimal;
import java.util.Optional;
import org.juno.core.application.command.fee.FeeCalculationContext;
import org.juno.core.application.command.transaction.DepositCommand;
import org.juno.core.application.port.in.fee.FeeCalculationUseCase;
import org.juno.core.application.port.in.transaction.DepositUseCase;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.port.client.gateway.PaymentGatewayClient;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.domain.validator.transaction.IdempotentRequest;
import org.juno.core.domain.validator.transaction.TransactionValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for initiating wallet deposit transactions.
 *
 * <p>Orchestrates validation, fee calculation, gateway payment intent creation, and initial
 * transaction persistence.
 */
@Service
public class DepositService implements DepositUseCase {

  private final TransactionRepository transactionRepository;
  private final PaymentGatewayClient paymentGatewayClient;
  private final FeeCalculationUseCase feeCalculationUseCase;
  private final TransactionValidator validator;

  public DepositService(
      TransactionRepository transactionRepository,
      PaymentGatewayClient paymentGatewayClient,
      FeeCalculationUseCase feeCalculationUseCase,
      TransactionValidator transactionValidator) {
    this.transactionRepository = transactionRepository;
    this.paymentGatewayClient = paymentGatewayClient;
    this.feeCalculationUseCase = feeCalculationUseCase;
    this.validator = transactionValidator;
  }

  @Override
  @Transactional
  public Transaction deposit(DepositCommand depositCommand) {
    Optional<Transaction> replay =
        validator.findIdempotentReplay(
            depositCommand.idempotencyKey(),
            new IdempotentRequest(
                TransactionType.DEPOSIT,
                depositCommand.walletId(),
                null,
                depositCommand.amount(),
                depositCommand.currency()));
    if (replay.isPresent()) {
      return replay.get();
    }

    validator.validateWalletActive(depositCommand.walletId());
    validator.validatePositiveAmount(depositCommand.amount());

    PaymentGatewayProvider provider = paymentGatewayClient.getProvider(depositCommand.source());

    FeeCalculationContext feeContext =
        new FeeCalculationContext(
            provider,
            depositCommand.source(),
            TransactionType.DEPOSIT,
            depositCommand.amount(),
            depositCommand.currency());

    BigDecimal fee = feeCalculationUseCase.calculateFee(feeContext);

    validator.validateDepositCoversFee(depositCommand.amount(), fee);

    String gatewayRef =
        paymentGatewayClient.createPaymentIntent(
            depositCommand.amount(), depositCommand.currency(), depositCommand.source());

    return transactionRepository.save(
        Transaction.builder()
            .idempotencyKey(depositCommand.idempotencyKey())
            .walletId(depositCommand.walletId())
            .type(TransactionType.DEPOSIT)
            .status(TransactionStatus.INITIATED)
            .amount(depositCommand.amount())
            .feeAmount(fee)
            .currency(depositCommand.currency())
            .gatewayReference(gatewayRef)
            .gatewayProvider(provider.getValue())
            .build());
  }
}
