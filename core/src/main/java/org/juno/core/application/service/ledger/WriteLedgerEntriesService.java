/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.ledger;

import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.factory.ledger.LedgerEntryFactory;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.domain.entity.ledger.LedgerEntry;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for writing double-entry ledger records.
 *
 * <p>Writes a DEBIT and CREDIT pair atomically for completed transactions. Requires pre-computed
 * balances to ensure accurate before and after snapshots.
 */
@Service
public class WriteLedgerEntriesService implements WriteLedgerEntriesUseCase {

  private final LedgerRepository ledgerRepository;
  private final LedgerEntryFactory factory;

  public WriteLedgerEntriesService(LedgerRepository ledgerRepository, LedgerEntryFactory factory) {
    this.ledgerRepository = ledgerRepository;
    this.factory = factory;
  }

  @Override
  @Transactional
  public void execute(WriteLedgerEntriesCommand command) {
    LedgerEntry debit =
        factory.createDebit(
            command.transactionId(),
            command.sourceWalletId(),
            command.amount(),
            command.currency(),
            command.sourceBalance());
    LedgerEntry credit =
        factory.createCredit(
            command.transactionId(),
            command.destWalletId(),
            command.amount(),
            command.currency(),
            command.destBalance());
    ledgerRepository.save(debit);
    ledgerRepository.save(credit);
  }
}
