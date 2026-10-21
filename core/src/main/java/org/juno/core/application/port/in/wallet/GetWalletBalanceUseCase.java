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
