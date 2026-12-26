/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.juno.core.infrastructure.config.KafkaConfig.PAYMENT_COMPLETED_TOPIC;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.juno.core.domain.event.transaction.PaymentCompletedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

class KafkaPaymentEventPublisherTest {

  private KafkaTemplate<String, Object> kafkaTemplate;
  private KafkaPaymentEventPublisher publisher;
  private PaymentCompletedEvent event;
  private final UUID transactionId = UUID.randomUUID();

  @BeforeEach
  @SuppressWarnings("unchecked")
  void setUp() {
    kafkaTemplate = mock(KafkaTemplate.class);
    SendResult<String, Object> sendResult = mock(SendResult.class);
    when(sendResult.getRecordMetadata()).thenReturn(mock(RecordMetadata.class));
    when(kafkaTemplate.send(anyString(), anyString(), any()))
        .thenReturn(CompletableFuture.completedFuture(sendResult));

    event = mock(PaymentCompletedEvent.class);
    when(event.transactionId()).thenReturn(transactionId);

    publisher = new KafkaPaymentEventPublisher(kafkaTemplate);
  }

  @AfterEach
  void tearDown() {
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      TransactionSynchronizationManager.clearSynchronization();
    }
  }

  @Test
  void publishesImmediatelyWhenThereIsNoTransaction() {
    publisher.publishPaymentCompleted(event);

    verify(kafkaTemplate).send(PAYMENT_COMPLETED_TOPIC, transactionId.toString(), event);
  }

  @Test
  void waitsForTheCommitInsideATransaction() {
    TransactionSynchronizationManager.initSynchronization();

    publisher.publishPaymentCompleted(event);
    verifyNoInteractions(kafkaTemplate);

    assertThat(TransactionSynchronizationManager.getSynchronizations()).hasSize(1);
    TransactionSynchronizationManager.getSynchronizations()
        .forEach(TransactionSynchronization::afterCommit);

    verify(kafkaTemplate).send(PAYMENT_COMPLETED_TOPIC, transactionId.toString(), event);
  }

  @Test
  void neverPublishesWhenTheTransactionRollsBack() {
    TransactionSynchronizationManager.initSynchronization();

    publisher.publishPaymentCompleted(event);
    TransactionSynchronizationManager.getSynchronizations()
        .forEach(s -> s.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));

    verifyNoInteractions(kafkaTemplate);
  }
}
