/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.juno.core.application.command.wallet.CreateWalletCommand;
import org.juno.core.application.port.in.wallet.CreateWalletUseCase;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletType;
import org.juno.core.domain.exception.wallet.DuplicateWalletException;
import org.juno.core.infrastructure.messaging.dto.UserRegisteredMessage;
import org.mockito.ArgumentCaptor;

class UserRegisteredConsumerTest {

  private CreateWalletUseCase createWalletUseCase;
  private UserRegisteredConsumer consumer;

  @BeforeEach
  void setUp() {
    createWalletUseCase = mock(CreateWalletUseCase.class);
    consumer = new UserRegisteredConsumer(createWalletUseCase);
  }

  @Test
  void opensAPersonalPhpWalletOwnedByTheNewUser() {
    UUID userId = UUID.randomUUID();

    consumer.onUserRegistered(new UserRegisteredMessage(userId, "alice", "2026-11-29T00:00:00Z"));

    ArgumentCaptor<CreateWalletCommand> command =
        ArgumentCaptor.forClass(CreateWalletCommand.class);
    verify(createWalletUseCase).createWallet(command.capture());
    assertThat(command.getValue().ownerId()).isEqualTo(userId);
    assertThat(command.getValue().type()).isEqualTo(WalletType.PERSONAL);
    assertThat(command.getValue().currency()).isEqualTo(Currency.PHP);
  }

  @Test
  void aRedeliveredEventIsNotAnError() {
    doThrow(new DuplicateWalletException()).when(createWalletUseCase).createWallet(any());

    consumer.onUserRegistered(
        new UserRegisteredMessage(UUID.randomUUID(), "alice", "2026-11-29T00:00:00Z"));

    verify(createWalletUseCase).createWallet(any());
  }
}
