package org.watchdogs.juno.domain.validator.transaction;

import org.springframework.stereotype.Component;
import org.watchdogs.juno.domain.entity.wallet.Wallet;
import org.watchdogs.juno.domain.enums.wallet.WalletStatus;
import org.watchdogs.juno.domain.exception.transaction.DuplicateIdempotencyKeyException;
import org.watchdogs.juno.domain.exception.transaction.InsufficientFundsException;
import org.watchdogs.juno.domain.exception.transaction.InvalidAmountException;
import org.watchdogs.juno.domain.exception.wallet.SameWalletTransferException;
import org.watchdogs.juno.domain.exception.wallet.WalletCurrencyMismatchException;
import org.watchdogs.juno.domain.exception.wallet.WalletNotActiveException;
import org.watchdogs.juno.domain.exception.wallet.WalletNotFoundException;
import org.watchdogs.juno.domain.port.transaction.TransactionRepository;
import org.watchdogs.juno.domain.port.wallet.WalletRepository;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Domain validator for {@link org.watchdogs.juno.domain.entity.transaction.Transaction} business rules.
 * <p>
 * Encapsulates invariants that must hold before a transaction operation is allowed
 * to proceed. Depends on {@link WalletRepository} to query wallet state.
 * </p>
 */
@Component
public class TransactionValidator {

	private final TransactionRepository transactionRepository;
	private final WalletRepository walletRepository;

	public TransactionValidator(TransactionRepository transactionRepository, WalletRepository walletRepository) {
		this.transactionRepository = transactionRepository;
		this.walletRepository = walletRepository;
	}

	/**
	 * Validates that no transaction has already been recorded for the given idempotency key.
	 * */
	public void validateIdempotencyKey(String idempotencyKey) {
		transactionRepository.findByIdempotencyKey(idempotencyKey).ifPresent(existing -> {
			throw new DuplicateIdempotencyKeyException(existing);
		});
	}

	public void validateWalletActive(UUID walletId) {
		Wallet wallet = walletRepository.findById(walletId)
			   .orElseThrow(() -> new WalletNotFoundException(walletId));

		if (wallet.getStatus() == WalletStatus.FROZEN || wallet.getStatus() == WalletStatus.CLOSED) {
			throw new WalletNotActiveException(walletId, wallet.getStatus());
		}
	}

	public void validatePositiveAmount(BigDecimal amount) {
		if (amount.compareTo(BigDecimal.ZERO) <= 0)
			throw new InvalidAmountException(amount);
	}

	public void validateSufficientFunds(UUID walletId, BigDecimal balance, BigDecimal amount) {
		if (balance.compareTo(amount) < 0) {
			throw new InsufficientFundsException(walletId, balance, amount);
		}
	}

	public void validateCurrencyMatch(UUID sourceWalletId, UUID targetWalletId) {
		Wallet source = walletRepository.findById(sourceWalletId)
			   .orElseThrow(() -> new WalletNotFoundException(sourceWalletId));
		Wallet target = walletRepository.findById(targetWalletId)
			   .orElseThrow(() -> new WalletNotFoundException(targetWalletId));

		if (!source.getCurrency().equals(target.getCurrency())) {
			throw new WalletCurrencyMismatchException(source.getCurrency(), target.getCurrency());
		}
	}

	public void validateNotSameWallet(UUID sourceWalletId, UUID targetWalletId) {
		if (sourceWalletId.equals(targetWalletId)) {
			throw new SameWalletTransferException(sourceWalletId);
		}
	}
}
