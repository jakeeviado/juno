/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.domain.validator.transaction;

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

/**
 * Domain validator for {@link org.juno.core.domain.entity.transaction.Transaction} business rules.
 *
 * <p>Encapsulates invariants that must hold before a transaction operation is allowed to proceed.
 * Depends on {@link WalletRepository} to query wallet state.
 */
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

  /** Validates that the currency on the request is the currency of the given wallet. */
  public void validateRequestCurrency(UUID walletId, String currency) {
    Wallet wallet = walletRepository.findById(walletId).orElseThrow(WalletNotFoundException::new);

    if (currency == null || !wallet.getCurrency().name().equalsIgnoreCase(currency)) {
      throw new WalletCurrencyMismatchException();
    }
  }

  public void validateNotSameWallet(UUID sourceWalletId, UUID targetWalletId) {
    if (sourceWalletId.equals(targetWalletId)) {
      throw new SameWalletTransferException();
    }
  }
}
