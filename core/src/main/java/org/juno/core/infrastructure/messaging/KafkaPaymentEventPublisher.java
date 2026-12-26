/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.messaging;

import static org.juno.core.infrastructure.config.KafkaConfig.PAYMENT_COMPLETED_TOPIC;

import org.juno.core.application.port.out.event.PaymentEventPublisher;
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
/** Publishes payment events to Kafka, after the surrounding database transaction commits. */
@Component
public class KafkaPaymentEventPublisher implements PaymentEventPublisher {

  private static final Logger log = LoggerFactory.getLogger(KafkaPaymentEventPublisher.class);

  private final KafkaTemplate<String, Object> kafkaTemplate;

  public KafkaPaymentEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
  }

  @Override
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
