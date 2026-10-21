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
package org.juno.core.application.validator.transaction;

import java.math.BigDecimal;
import java.util.UUID;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.enums.wallet.WalletStatus;
import org.juno.core.domain.exception.transaction.DepositAmountInsufficientException;
import org.juno.core.domain.exception.transaction.IdempotencyConflictException;
import org.juno.core.domain.exception.transaction.InsufficientFundsException;
import org.juno.core.domain.exception.transaction.InvalidAmountException;
import org.juno.core.domain.exception.wallet.SameWalletTransferException;
import org.juno.core.domain.exception.wallet.WalletCurrencyMismatchException;
import org.juno.core.domain.exception.wallet.WalletNotActiveException;
import org.juno.core.domain.exception.wallet.WalletNotFoundException;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.domain.port.repository.wallet.WalletRepository;
import org.springframework.stereotype.Component;

/**
 * Domain validator for {@link org.juno.core.domain.entity.transaction.Transaction} business rules.
 *
 * <p>Encapsulates invariants that must hold before a transaction operation is allowed to proceed.
 * Depends on {@link WalletRepository} to query wallet state.
 */
@Component
public class TransactionValidator {

  private final TransactionRepository transactionRepository;
  private final WalletRepository walletRepository;

  public TransactionValidator(
      TransactionRepository transactionRepository, WalletRepository walletRepository) {
    this.transactionRepository = transactionRepository;
    this.walletRepository = walletRepository;
  }

  /** Validates that no transaction has already been recorded for the given idempotency key. */
  public void validateIdempotencyKey(String idempotencyKey) {
    transactionRepository
        .findByIdempotencyKey(idempotencyKey)
        .ifPresent(
            existing -> {
              throw new IdempotencyConflictException();
            });
  }

  public void validateWalletActive(UUID walletId) {
    Wallet wallet = walletRepository.findById(walletId).orElseThrow(WalletNotFoundException::new);

    if (wallet.getStatus() == WalletStatus.FROZEN || wallet.getStatus() == WalletStatus.CLOSED) {
      throw new WalletNotActiveException();
    }
  }

  public void validatePositiveAmount(BigDecimal amount) {
    if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new InvalidAmountException();
  }

  /** Used by WithdrawalService and TransferService (Money Out operations). */
  public void validateSufficientFunds(BigDecimal balance, BigDecimal amount) {
    if (balance.compareTo(amount) < 0) {
      throw new InsufficientFundsException();
    }
  }

  /** Validates that the deposit amount is greater than the transaction fee. */
  public void validateDepositCoversFee(BigDecimal amount, BigDecimal fee) {
    if (fee != null && amount.compareTo(fee) <= 0) {
      throw new DepositAmountInsufficientException();
    }
  }

  public void validateCurrencyMatch(UUID sourceWalletId, UUID targetWalletId) {
    Wallet source =
        walletRepository.findById(sourceWalletId).orElseThrow(WalletNotFoundException::new);
    Wallet target =
        walletRepository.findById(targetWalletId).orElseThrow(WalletNotFoundException::new);

    if (!source.getCurrency().equals(target.getCurrency())) {
      throw new WalletCurrencyMismatchException();
    }
  }

  public void validateNotSameWallet(UUID sourceWalletId, UUID targetWalletId) {
    if (sourceWalletId.equals(targetWalletId)) {
      throw new SameWalletTransferException();
    }
  }
}
