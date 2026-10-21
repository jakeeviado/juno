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
package org.juno.core.infrastructure.messaging;

import static org.juno.core.infrastructure.config.KafkaConfig.PAYMENT_COMPLETED_TOPIC;

import org.juno.core.domain.event.transaction.PaymentCompletedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Publishes domain events to Kafka topics after a 'successful' transaction commit.
 *
 * <p>All {@code publish*} methods are transaction-aware. If called within an active Spring
 * transaction, the Kafka send is deferred to {@code afterCommit()} via {@link
 * TransactionSynchronizationManager} - ensuring no event is published for a transaction that later
 * rolls back. If called outside a transaction (e.g. in unit tests or non-transactional contexts),
 * the event is published immediately.
 *
 * <p>Kafka send failures are logged but never rethrow - a publishing failure must never roll back
 * or affect the outcome of the originating transaction.
 */
@Component
public class PaymentEventPublisher {

  private static final Logger log = LoggerFactory.getLogger(PaymentEventPublisher.class);

  private final KafkaTemplate<String, Object> kafkaTemplate;

  public PaymentEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
  }

  public void publishPaymentCompleted(PaymentCompletedEvent event) {
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      TransactionSynchronizationManager.registerSynchronization(
          new TransactionSynchronization() {
            @Override
            public void afterCommit() {
              doPublishPaymentCompleted(event);
            }
          });
    } else {
      doPublishPaymentCompleted(event);
    }
  }

  private void doPublishPaymentCompleted(PaymentCompletedEvent event) {
    kafkaTemplate
        .send(PAYMENT_COMPLETED_TOPIC, event.transactionId().toString(), event)
        .whenComplete(
            (result, ex) -> {
              if (ex != null) {
                log.error(
                    "Failed to publish PaymentCompletedEvent for transaction {}: {}",
                    event.transactionId(),
                    ex.getMessage());
              } else {
                log.info(
                    "Published PaymentCompletedEvent for transaction {} to partition {}",
                    event.transactionId(),
                    result.getRecordMetadata().partition());
              }
            });
  }
}
