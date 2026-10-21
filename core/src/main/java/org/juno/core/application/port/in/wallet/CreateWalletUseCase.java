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
package org.juno.core.application.port.in.wallet;

import org.juno.core.application.command.wallet.CreateWalletCommand;
import org.juno.core.domain.entity.wallet.Wallet;

/**
 * Input port interface for creating a new wallet.
 *
 * <p>Defines the boundary for creating wallets using command payloads, keeping the core application
 * logic independent of web or infrastructure details.
 */
public interface CreateWalletUseCase {

  /**
   * Creates and persists a new wallet.
   *
   * @param createWalletCommand create wallet command payload.
   * @return the newly created and persisted {@link Wallet}.
   */
  Wallet createWallet(CreateWalletCommand createWalletCommand);
}
