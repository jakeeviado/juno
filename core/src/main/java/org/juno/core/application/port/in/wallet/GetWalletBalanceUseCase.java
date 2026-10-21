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

/**
 * Domain service contract for retrieving the computed balance of a {@link
 * org.juno.core.domain.entity.wallet.Wallet}.
 *
 * <p>Balance is not stored directly on the wallet — it is derived by aggregating ledger entries.
 * Implementations are responsible for that aggregation.
 *
 * <p>Do not call the use case implementation directly; depend on this interface instead.
 */
public interface GetWalletBalanceUseCase {

  /**
   * Computes and returns the current balance of the wallet identified by the given ID.
   *
   * @param walletId the UUID of the wallet whose balance is to be computed
   * @return a {@link WalletBalance} containing the computed balance and metadata
   * @throws org.juno.core.domain.exception.wallet.WalletNotFoundException if no wallet exists for
   *     the given ID
   */
  WalletBalance getBalance(UUID walletId);
}
