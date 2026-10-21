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
package org.juno.core.application.service.wallet;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.juno.core.application.port.in.wallet.GetWalletBalanceUseCase;
import org.juno.core.application.result.wallet.WalletBalance;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.exception.wallet.WalletNotFoundException;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.wallet.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case for retrieving the computed balance of a wallet.
 *
 * <p>A balance is derived from {@code ledger_entries} computed in real time, it is never read from
 * a stored field.
 */
@Service
@Transactional(readOnly = true)
public class GetWalletBalanceService implements GetWalletBalanceUseCase {
  private final WalletRepository walletRepository;
  private final LedgerRepository ledgerRepository;

  public GetWalletBalanceService(
      WalletRepository walletRepository, LedgerRepository ledgerRepository) {
    this.walletRepository = walletRepository;
    this.ledgerRepository = ledgerRepository;
  }

  @Override
  public WalletBalance getBalance(UUID walletId) {
    Wallet wallet = walletRepository.findById(walletId).orElseThrow(WalletNotFoundException::new);
    BigDecimal balance = ledgerRepository.computeBalanceByWalletId(walletId);
    return new WalletBalance(walletId, balance, wallet.getCurrency().name(), Instant.now());
  }
}
