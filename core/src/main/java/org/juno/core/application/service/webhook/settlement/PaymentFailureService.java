/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.webhook.settlement;

import org.juno.core.application.command.webhook.PaymentFailureCommand;
import org.juno.core.application.port.in.transaction.WithdrawalHoldUseCase;
import org.juno.core.application.port.in.webhook.settlement.PaymentFailureUseCase;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for processing failed payment intent notifications.
 *
 * <p>Updates the associated transaction status to failed if it has not already reached a terminal
 * state. A failed withdrawal also gets its reserved funds released back to the wallet.
 */
@Service
public class PaymentFailureService implements PaymentFailureUseCase {

  private static final Logger log = LoggerFactory.getLogger(PaymentFailureService.class);
  private final TransactionRepository transactionRepository;
  private final WithdrawalHoldUseCase withdrawalHoldUseCase;

  public PaymentFailureService(
      TransactionRepository transactionRepository, WithdrawalHoldUseCase withdrawalHoldUseCase) {
    this.transactionRepository = transactionRepository;
    this.withdrawalHoldUseCase = withdrawalHoldUseCase;
  }

  @Transactional
  public void handleFailure(PaymentFailureCommand command) {
    log.info(
        "Processing payment failure webhook for gateway reference: {}", command.gatewayReference());

    Transaction transaction =
        transactionRepository
            .findByGatewayReferenceForUpdate(command.gatewayReference())
            .orElseThrow(
                () -> {
                  log.error(
                      "Transaction not found for gateway reference: {}",
                      command.gatewayReference());
                  return new EntityNotFoundException();
                });

    if (transaction.getStatus() == TransactionStatus.COMPLETED
        || transaction.getStatus() == TransactionStatus.FAILED) {
      log.info(
          "Transaction {} is already in terminal state: {}; skipping failure processing",
          transaction.getId(),
          transaction.getStatus());
      return;
    }

    if (transaction.getType() == TransactionType.WITHDRAWAL) {
      withdrawalHoldUseCase.release(transaction.getId());
      log.info(
          "Released the hold of failed withdrawal {} for gateway reference: {}",
          transaction.getId(),
          command.gatewayReference());
      return;
    }

    transaction.failed();
    transactionRepository.save(transaction);
    log.info(
        "Successfully marked transaction {} as FAILED for gateway reference: {}",
        transaction.getId(),
        command.gatewayReference());
  }
}
