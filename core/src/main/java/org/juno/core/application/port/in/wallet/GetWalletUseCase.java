/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.port.in.wallet;

import java.util.UUID;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.exception.wallet.WalletNotFoundException;

/** Input port interface for retrieving wallet details. */
public interface GetWalletUseCase {

  /**
   * Retrieves wallet details by its unique identifier.
   *
   * @param walletId unique wallet identifier.
   * @return the matching {@link Wallet}.
   * @throws WalletNotFoundException if no wallet exists for the given ID.
   */
  Wallet getDetails(UUID walletId);
}
