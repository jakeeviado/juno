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
