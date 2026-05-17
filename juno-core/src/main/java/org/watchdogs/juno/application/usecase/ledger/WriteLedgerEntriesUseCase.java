package org.watchdogs.juno.application.usecase.ledger;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.watchdogs.juno.application.command.ledger.WriteLedgerEntriesCommand;
import org.watchdogs.juno.domain.entity.ledger.LedgerEntry;
import org.watchdogs.juno.domain.factory.ledger.LedgerEntryFactory;
import org.watchdogs.juno.domain.port.ledger.LedgerRepository;
import org.watchdogs.juno.domain.service.ledger.WriteLedgerEntriesService;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Writes exactly two ledger entries — DEBIT then CREDIT — for every
 * completed transaction. Both writes occur in the same transaction;
 * if either fails the entire operation rolls back.
 *
 * <p>Callers must supply the pre-computed balance of each wallet
 * immediately before this call, so balance_before/after are accurate.</p>
 */
@Service
public class WriteLedgerEntriesUseCase implements WriteLedgerEntriesService {

	private final LedgerRepository ledgerRepository;
	private final LedgerEntryFactory factory;

	public WriteLedgerEntriesUseCase(LedgerRepository ledgerRepository, LedgerEntryFactory factory) {
		this.ledgerRepository = ledgerRepository;
		this.factory = factory;
	}

	@Override
	@Transactional
	public void execute(WriteLedgerEntriesCommand command) {
		LedgerEntry debit  = factory.createDebit(command.transactionId(), command.sourceWalletId(), command.amount(), command.currency(), command.sourceBalance());
		LedgerEntry credit = factory.createCredit(command.transactionId(), command.destWalletId(), command.amount(), command.currency(), command.destBalance());
		ledgerRepository.save(debit);
		ledgerRepository.save(credit);
	}
}
