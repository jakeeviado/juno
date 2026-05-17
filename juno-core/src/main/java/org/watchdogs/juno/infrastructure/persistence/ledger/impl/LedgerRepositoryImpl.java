package org.watchdogs.juno.infrastructure.persistence.ledger.impl;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.watchdogs.juno.domain.entity.ledger.LedgerEntry;
import org.watchdogs.juno.domain.port.ledger.LedgerRepository;
import org.watchdogs.juno.infrastructure.persistence.ledger.LedgerJpaRepository;

import java.math.BigDecimal;
import java.util.UUID;

@Repository
public class LedgerRepositoryImpl implements LedgerRepository {

	private final LedgerJpaRepository ledgerJpaRepository;

	public LedgerRepositoryImpl(LedgerJpaRepository ledgerJpaRepository) {
		this.ledgerJpaRepository = ledgerJpaRepository;
	}

	@Transactional(readOnly = true, propagation = Propagation.REQUIRED)
	@Override
	public BigDecimal computeBalanceByWalletId(UUID walletId) {
		return ledgerJpaRepository.computeBalanceByWalletId(walletId);
	}

	@Override
	public LedgerEntry save(LedgerEntry entry) {
		return ledgerJpaRepository.save(entry);
	}
}
