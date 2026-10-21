/*
 * Juno Core: Digital Wallet and Payment Microservice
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

import java.math.BigDecimal;
import org.juno.core.application.command.fee.FeeCalculationContext;
import org.juno.core.application.command.transaction.WithdrawCommand;
import org.juno.core.application.port.in.fee.FeeCalculationUseCase;
import org.juno.core.application.port.in.transaction.WithdrawUseCase;
import org.juno.core.application.validator.transaction.TransactionValidator;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.port.client.gateway.PaymentGatewayClient;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application Service responsible for initiating wallet withdrawal operations.
 *
 * <p>Implements the {@link WithdrawUseCase} contract to register and initiate external fund payout
 * requests from a specified wallet.
 *
 * <p><b>Execution Workflow:</b>
 *
 * <ol>
 *   <li>Validates input idempotency constraints using {@link TransactionValidator}.
 *   <li>Persists an initial {@link Transaction} record configured as {@link
 *       TransactionType#WITHDRAWAL} in {@link TransactionStatus#PENDING} status.
 * </ol>
 *
 * @see WithdrawUseCase
 * @see TransactionRepository
 * @see TransactionValidator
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
    validator.validateIdempotencyKey(withdrawCommand.idempotencyKey());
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
