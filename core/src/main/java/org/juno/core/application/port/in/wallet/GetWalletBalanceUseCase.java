/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.port.in.wallet;

import java.util.UUID;
import org.juno.core.application.result.wallet.WalletBalance;
import org.juno.core.domain.exception.wallet.WalletNotFoundException;

/**
 * Input port interface for retrieving the computed balance of a wallet.
 *
 * <p>Balance is derived dynamically by aggregating ledger entries rather than stored directly.
 */
public interface GetWalletBalanceUseCase {

  /**
   * Computes and returns the current balance of the specified wallet.
   *
   * @param walletId unique wallet identifier.
   * @return a {@link WalletBalance} containing the computed balance and metadata.
   * @throws WalletNotFoundException if no wallet exists for the given ID.
   */
  WalletBalance getBalance(UUID walletId);
}
