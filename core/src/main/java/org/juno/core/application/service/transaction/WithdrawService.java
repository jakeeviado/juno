/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.transaction;

import java.math.BigDecimal;
import org.juno.core.application.command.fee.FeeCalculationContext;
import org.juno.core.application.command.transaction.WithdrawCommand;
import org.juno.core.application.port.in.fee.FeeCalculationUseCase;
import org.juno.core.application.port.in.transaction.WithdrawUseCase;
import org.juno.core.application.port.in.transaction.WithdrawalHoldUseCase;
import org.juno.core.application.result.transaction.WithdrawalReservation;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.port.client.gateway.PaymentGatewayClient;
import org.juno.core.domain.validator.transaction.TransactionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Application service for initiating wallet withdrawals.
 *
 * <p>A withdrawal is three steps, each in its own short database transaction, with the network call
 * between them outside any transaction:
 *
 * <ol>
 *   <li>reserve: record the PENDING withdrawal and move {@code amount + fee} into the hold wallet,
 *       so the funds are unavailable from this moment on
 *   <li>call the payment gateway, holding no database connection and no row lock
 *   <li>attach the gateway reference; or, if the gateway call failed, release the hold
 * </ol>
 *
 * <p>This class is intentionally not {@code @Transactional}. Wrapping it would put the gateway call
 * back inside a transaction, holding a connection and the wallet locks for as long as the gateway
 * takes to answer, and a slow gateway would stall every operation on those wallets.
 *
 * <p>Known limitation: if the process dies between step 1 and step 3, the withdrawal stays PENDING
 * with its hold in place and no gateway reference. The money is safe (it is in the hold wallet, not
 * lost or double-spent) but needs a reconciliation job to resolve; that job is not part of this
 * class. Likewise, a gateway call that fails after the gateway already acted (a timeout, say) is
 * treated as a failure and releases the hold; forwarding the idempotency key to the gateway is the
 * way to make that retry-safe.
 */
@Service
public class WithdrawService implements WithdrawUseCase {

  private static final Logger log = LoggerFactory.getLogger(WithdrawService.class);

  private final WithdrawalHoldUseCase withdrawalHoldUseCase;
  private final FeeCalculationUseCase feeCalculationUseCase;
  private final PaymentGatewayClient paymentGatewayClient;
  private final TransactionValidator validator;

  public WithdrawService(
      WithdrawalHoldUseCase withdrawalHoldUseCase,
      FeeCalculationUseCase feeCalculationUseCase,
      PaymentGatewayClient paymentGatewayClient,
      TransactionValidator transactionValidator) {
    this.withdrawalHoldUseCase = withdrawalHoldUseCase;
    this.feeCalculationUseCase = feeCalculationUseCase;
    this.paymentGatewayClient = paymentGatewayClient;
    this.validator = transactionValidator;
  }

  @Override
  public Transaction withdraw(WithdrawCommand command) {
    if (TransactionSynchronizationManager.isActualTransactionActive()) {
      // the gateway call below must never run inside a caller's transaction
      throw new IllegalStateException("withdraw() must not be called inside a transaction");
    }

    validator.validatePositiveAmount(command.amount());

    PaymentGatewayProvider provider = paymentGatewayClient.getProvider(command.source());
    BigDecimal fee =
        feeCalculationUseCase.calculateFee(
            new FeeCalculationContext(
                provider,
                command.source(),
                TransactionType.WITHDRAWAL,
                command.amount(),
                command.currency()));

    WithdrawalReservation reservation = withdrawalHoldUseCase.reserve(command, provider, fee);
    if (reservation.replayed()) {
      return reservation.transaction();
    }
    Transaction pending = reservation.transaction();

    String gatewayReference;
    try {
      gatewayReference =
          paymentGatewayClient.createPaymentIntent(
              command.amount(), command.currency(), command.source());
    } catch (RuntimeException gatewayFailure) {
      log.warn(
          "Gateway rejected withdrawal {}; releasing its hold: {}",
          pending.getId(),
          gatewayFailure.getMessage());
      releaseAfterGatewayFailure(pending, gatewayFailure);
      throw gatewayFailure;
    }

    return withdrawalHoldUseCase.attachGatewayReference(pending.getId(), gatewayReference);
  }

  private void releaseAfterGatewayFailure(Transaction pending, RuntimeException gatewayFailure) {
    try {
      withdrawalHoldUseCase.release(pending.getId());
    } catch (RuntimeException releaseFailure) {
      // keep the original failure as the one that propagates
      gatewayFailure.addSuppressed(releaseFailure);
      log.error(
          "Could not release the hold for withdrawal {}; it stays PENDING and needs reconciliation",
          pending.getId(),
          releaseFailure);
    }
  }
}
