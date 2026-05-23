package org.juno.core.application.usecase.wallet;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.model.wallet.WalletBalance;
import org.juno.core.domain.exception.wallet.WalletNotFoundException;
import org.juno.core.domain.port.ledger.LedgerRepository;
import org.juno.core.domain.port.wallet.WalletRepository;
import org.juno.core.domain.service.wallet.GetWalletBalanceService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Use case for retrieving the computed balance of a wallet.
 * <p>
 * A balance is derived from {@code ledger_entries} computed in real time,
 * it is never read from a stored field.
 * </p>
 */
@Service
@Transactional(readOnly = true)
public class GetWalletBalanceUseCase implements GetWalletBalanceService {
	private final WalletRepository walletRepository;
	private final LedgerRepository ledgerRepository;

	public GetWalletBalanceUseCase(WalletRepository walletRepository, LedgerRepository ledgerRepository) {
		this.walletRepository = walletRepository;
		this.ledgerRepository = ledgerRepository;
	}

	/**
	 * Returns the current balance of a wallet computed from all ledger entries.
	 */
	@Override
	public WalletBalance getBalance(UUID walletId) {
		Wallet wallet = walletRepository.findById(walletId).orElseThrow(() -> new WalletNotFoundException(walletId));
		BigDecimal balance = ledgerRepository.computeBalanceByWalletId(walletId);
		return new WalletBalance(walletId, balance, wallet.getCurrency().name(), Instant.now());
	}
}
