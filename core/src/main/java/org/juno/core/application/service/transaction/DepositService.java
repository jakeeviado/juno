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
import org.juno.core.application.command.transaction.DepositCommand;
import org.juno.core.application.port.in.fee.FeeCalculationUseCase;
import org.juno.core.application.port.in.transaction.DepositUseCase;
import org.juno.core.application.validator.transaction.TransactionValidator;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.port.client.gateway.PaymentGatewayClient;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application Service responsible for initiating wallet deposit transactions.
 *
 * <p>Implements the {@link DepositUseCase} contract to manage the initial lifecycle phase of a
 * wallet deposit.
 *
 * <p><b>Execution Workflow:</b>
 *
 * <ol>
 *   <li>Validates idempotency keys, target wallet activity status, and deposit amount limits via
 *       {@link TransactionValidator}.
 *   <li>Creates a payment intent with the external payment provider using the outbound {@link
 *       PaymentGatewayClient} port.
 *   <li>Persists an initial {@link Transaction} entity in {@link TransactionStatus#INITIATED} state
 *       with the external gateway reference.
 * </ol>
 *
 * @see DepositUseCase
 * @see DepositCommand
 * @see PaymentGatewayClient
 * @see TransactionRepository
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
    validator.validateIdempotencyKey(depositCommand.idempotencyKey());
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
