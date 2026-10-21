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
package org.juno.core.application.service.ledger;

import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.factory.ledger.LedgerEntryFactory;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.domain.entity.ledger.LedgerEntry;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Writes exactly two ledger entries — DEBIT then CREDIT — for every completed transaction. Both
 * writes occur in the same transaction; if either fails the entire operation rolls back.
 *
 * <p>Callers must supply the pre-computed balance of each wallet immediately before this call, so
 * balance_before/after are accurate.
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
