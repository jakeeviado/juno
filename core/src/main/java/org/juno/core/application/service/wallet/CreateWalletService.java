/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.wallet;

import org.juno.core.application.command.wallet.CreateWalletCommand;
import org.juno.core.application.factory.wallet.WalletFactory;
import org.juno.core.application.port.in.wallet.CreateWalletUseCase;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.port.repository.wallet.WalletRepository;
import org.juno.core.domain.validator.wallet.WalletValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for creating a new wallet.
 *
 * <p>Orchestrates duplicate validation, wallet construction, and atomic persistence.
 */
@Service
@Transactional
public class CreateWalletService implements CreateWalletUseCase {
  private final WalletRepository walletRepository;
  private final WalletValidator walletValidator;
  private final WalletFactory walletFactory;

  public CreateWalletService(
      WalletRepository walletRepository,
      WalletValidator walletValidator,
      WalletFactory walletFactory) {
    this.walletRepository = walletRepository;
    this.walletValidator = walletValidator;
    this.walletFactory = walletFactory;
  }

  @Override
  public Wallet createWallet(CreateWalletCommand createWalletCommand) {
    walletValidator.validateNoDuplicate(
        createWalletCommand.ownerId(), createWalletCommand.type(), createWalletCommand.currency());
    Wallet wallet = walletFactory.create(createWalletCommand);
    return walletRepository.save(wallet);
  }
}
