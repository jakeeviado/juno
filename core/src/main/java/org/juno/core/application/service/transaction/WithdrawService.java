/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.application.service.transaction;

import java.math.BigDecimal;
import java.util.Optional;
import org.juno.core.application.command.fee.FeeCalculationContext;
import org.juno.core.application.command.transaction.WithdrawCommand;
import org.juno.core.application.port.in.fee.FeeCalculationUseCase;
import org.juno.core.application.port.in.transaction.WithdrawUseCase;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.port.client.gateway.PaymentGatewayClient;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.domain.validator.transaction.IdempotentRequest;
import org.juno.core.domain.validator.transaction.TransactionValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for initiating wallet withdrawal operations.
 *
 * <p>Orchestrates validation, fee calculation, gateway payout intent creation, and initial
 * transaction persistence.
 */
@Service
public class WithdrawService implements WithdrawUseCase {

  private final TransactionRepository transactionRepository;
  private final LedgerRepository ledgerRepository;
  private final FeeCalculationUseCase feeCalculationUseCase;
  private final PaymentGatewayClient paymentGatewayClient;
  private final TransactionValidator validator;

  public WithdrawService(
      TransactionRepository transactionRepository,
      LedgerRepository ledgerRepository,
      FeeCalculationUseCase feeCalculationUseCase,
      PaymentGatewayClient paymentGatewayClient,
      TransactionValidator transactionValidator) {
    this.transactionRepository = transactionRepository;
    this.ledgerRepository = ledgerRepository;
    this.feeCalculationUseCase = feeCalculationUseCase;
    this.paymentGatewayClient = paymentGatewayClient;
    this.validator = transactionValidator;
  }

  @Override
  @Transactional
  public Transaction withdraw(WithdrawCommand withdrawCommand) {
    Optional<Transaction> replay =
        validator.findIdempotentReplay(
            withdrawCommand.idempotencyKey(),
            new IdempotentRequest(
                TransactionType.WITHDRAWAL,
                withdrawCommand.walletId(),
                null,
                withdrawCommand.amount(),
                withdrawCommand.currency()));
    if (replay.isPresent()) {
      return replay.get();
    }

    validator.validateWalletActive(withdrawCommand.walletId());
    validator.validatePositiveAmount(withdrawCommand.amount());

    PaymentGatewayProvider provider = paymentGatewayClient.getProvider(withdrawCommand.source());

    FeeCalculationContext feeContext =
        new FeeCalculationContext(
            provider,
            withdrawCommand.source(),
            TransactionType.WITHDRAWAL,
            withdrawCommand.amount(),
            withdrawCommand.currency());

    BigDecimal fee = feeCalculationUseCase.calculateFee(feeContext);

    BigDecimal walletBalance =
        ledgerRepository.computeBalanceByWalletId(withdrawCommand.walletId());

    BigDecimal totalDebitAmount = withdrawCommand.amount().add(fee);
    validator.validateSufficientFunds(walletBalance, totalDebitAmount);

    String gatewayRef =
        paymentGatewayClient.createPaymentIntent(
            withdrawCommand.amount(), withdrawCommand.currency(), withdrawCommand.source());

    return transactionRepository.save(
        Transaction.builder()
            .idempotencyKey(withdrawCommand.idempotencyKey())
            .walletId(withdrawCommand.walletId())
            .type(TransactionType.WITHDRAWAL)
            .status(TransactionStatus.PENDING)
            .amount(withdrawCommand.amount())
            .feeAmount(fee)
            .currency(withdrawCommand.currency())
            .gatewayReference(gatewayRef)
            .gatewayProvider(provider.getValue())
            .build());
  }
}
