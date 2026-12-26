/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.factory.wallet;

import java.time.Instant;
import java.util.Date;
import org.juno.core.application.command.wallet.CreateWalletCommand;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.enums.wallet.WalletStatus;
import org.springframework.stereotype.Component;

/**
 * Factory responsible for constructing new {@link Wallet} instances.
 *
 * <p>Centralizes creation logic so defaults (e.g., {@link WalletStatus#ACTIVE}, timestamps) are
 * applied consistently, keeping use cases free of boilerplate setup.
 */
@Component
public class WalletFactory {

  /**
   * Creates a new unpersisted instance from the specified command.
   *
   * @param createWalletCommand the incoming wallet creation command.
   * @return A new {@link Wallet} instance.
   */
  public Wallet create(CreateWalletCommand createWalletCommand) {
    Wallet wallet = new Wallet();
    Date now = Date.from(Instant.now());
    wallet.setOwnerId(createWalletCommand.ownerId());
    wallet.setType(createWalletCommand.type());
    wallet.setCurrency(createWalletCommand.currency());
    wallet.setStatus(WalletStatus.ACTIVE);
    wallet.setCreatedAt(now);
    wallet.setUpdatedAt(now);
    return wallet;
  }
}
