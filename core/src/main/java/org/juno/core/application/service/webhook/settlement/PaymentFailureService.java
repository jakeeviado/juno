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
package org.juno.core.application.service.webhook.settlement;

import org.juno.core.application.command.webhook.PaymentFailureCommand;
import org.juno.core.application.port.in.webhook.settlement.PaymentFailureUseCase;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application Use Case responsible for processing failed payment intent notifications.
 *
 * <p>Updates the associated transaction status to failed if it has not already reached a terminal
 * state.
 */
@Service
public class PaymentFailureService implements PaymentFailureUseCase {

  private static final Logger log = LoggerFactory.getLogger(PaymentFailureService.class);
  private final TransactionRepository transactionRepository;

  /**
   * Constructs a new {@link PaymentFailureService}.
   *
   * @param transactionRepository the repository for managing transaction entities
   */
  public PaymentFailureService(TransactionRepository transactionRepository) {
    this.transactionRepository = transactionRepository;
  }

  /**
   * Executes the payment failure workflow for the given command.
   *
   * @param command the command containing the gateway reference of the failed payment
   * @throws EntityNotFoundException if no transaction matches the gateway reference
   */
  @Transactional
  public void handleFailure(PaymentFailureCommand command) {
    log.info(
        "Processing payment failure webhook for gateway reference: {}", command.gatewayReference());

    Transaction transaction =
        transactionRepository
            .findByGatewayReference(command.gatewayReference())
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

    transaction.failed();
    transactionRepository.save(transaction);
    log.info(
        "Successfully marked transaction {} as FAILED for gateway reference: {}",
        transaction.getId(),
        command.gatewayReference());
  }
}
