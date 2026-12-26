/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.messaging;

import static org.juno.core.infrastructure.config.KafkaConfig.USER_REGISTERED_TOPIC;

import org.juno.core.application.command.wallet.CreateWalletCommand;
import org.juno.core.application.port.in.wallet.CreateWalletUseCase;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletType;
import org.juno.core.domain.exception.wallet.DuplicateWalletException;
import org.juno.core.infrastructure.messaging.dto.UserRegisteredMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Opens a personal PHP wallet for every user the auth service registers.
 *
 * <p>Kafka delivers at least once, so the same event can arrive twice. A wallet that already exists
 * for the user is not an error; it is logged and skipped.
 */
@Component
public class UserRegisteredConsumer {

  private static final Logger log = LoggerFactory.getLogger(UserRegisteredConsumer.class);

  private final CreateWalletUseCase createWalletUseCase;

  public UserRegisteredConsumer(CreateWalletUseCase createWalletUseCase) {
    this.createWalletUseCase = createWalletUseCase;
  }

  // The auth service sends no type headers, so the target type is fixed here instead.
  @KafkaListener(
      topics = USER_REGISTERED_TOPIC,
      properties = {
        "spring.json.value.default.type=org.juno.core.infrastructure.messaging.dto.UserRegisteredMessage",
        "spring.json.use.type.headers=false"
      })
  public void onUserRegistered(UserRegisteredMessage message) {
    try {
      createWalletUseCase.createWallet(
          new CreateWalletCommand(message.userId(), WalletType.PERSONAL, Currency.PHP));
      log.info("Created wallet for new user {}", message.userId());
    } catch (DuplicateWalletException e) {
      log.info("Wallet already exists for user {}, skipping", message.userId());
    }
  }
}
