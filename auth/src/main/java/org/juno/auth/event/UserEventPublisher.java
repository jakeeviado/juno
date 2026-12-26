/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.auth.event;

import static org.juno.auth.config.KafkaConfig.USER_REGISTERED_TOPIC;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Publishes user events after the surrounding transaction commits, so no event is sent for a user
 * that was rolled back.
 *
 * <p>Known gap: this is not an outbox. If Kafka is down at that moment the failure is logged and
 * the event is lost, and the user ends up with no wallet.
 */
@Component
public class UserEventPublisher {

  private static final Logger log = LoggerFactory.getLogger(UserEventPublisher.class);

  private final KafkaTemplate<String, Object> kafkaTemplate;

  public UserEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
  }

  public void publishUserRegistered(UserRegisteredEvent event) {
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      TransactionSynchronizationManager.registerSynchronization(
          new TransactionSynchronization() {
            @Override
            public void afterCommit() {
              send(event);
            }
          });
    } else {
      send(event);
    }
  }

  private void send(UserRegisteredEvent event) {
    kafkaTemplate
        .send(USER_REGISTERED_TOPIC, event.userId().toString(), event)
        .whenComplete(
            (result, ex) -> {
              if (ex != null) {
                log.error(
                    "Failed to publish UserRegisteredEvent for user {}: {}",
                    event.userId(),
                    ex.getMessage());
              } else {
                log.info("Published UserRegisteredEvent for user {}", event.userId());
              }
            });
  }
}
