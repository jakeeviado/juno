/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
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
