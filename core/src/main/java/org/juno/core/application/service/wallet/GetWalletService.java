/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.core.application.service.wallet;

import java.util.UUID;
import org.juno.core.application.port.in.wallet.GetWalletUseCase;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.exception.wallet.WalletNotFoundException;
import org.juno.core.domain.port.repository.wallet.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Application service for retrieving wallet details. */
@Service
@Transactional(readOnly = true)
public class GetWalletService implements GetWalletUseCase {

  private final WalletRepository walletRepository;

  public GetWalletService(WalletRepository walletRepository) {
    this.walletRepository = walletRepository;
  }

  @Override
  public Wallet getDetails(UUID walletId) {
    return walletRepository.findById(walletId).orElseThrow(WalletNotFoundException::new);
  }
}
