/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.config;

import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.domain.port.repository.wallet.WalletRepository;
import org.juno.core.domain.validator.transaction.TransactionValidator;
import org.juno.core.domain.validator.wallet.WalletValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainServiceConfig {

  @Bean
  public WalletValidator walletValidator(WalletRepository walletRepository) {
    return new WalletValidator(walletRepository);
  }

  @Bean
  public TransactionValidator transactionValidator(
      TransactionRepository transactionRepository, WalletRepository walletRepository) {
    return new TransactionValidator(transactionRepository, walletRepository);
  }
}
