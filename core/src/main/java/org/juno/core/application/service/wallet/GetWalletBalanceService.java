/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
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
 * Application service for retrieving the computed balance of a wallet.
 *
 * <p>Balances are derived dynamically by aggregating ledger entries in real time.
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
