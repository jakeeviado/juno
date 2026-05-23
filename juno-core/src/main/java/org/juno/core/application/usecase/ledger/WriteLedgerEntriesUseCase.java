package org.juno.core.application.usecase.ledger;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.domain.entity.ledger.LedgerEntry;
import org.juno.core.domain.factory.ledger.LedgerEntryFactory;
import org.juno.core.domain.port.ledger.LedgerRepository;
import org.juno.core.domain.service.ledger.WriteLedgerEntriesService;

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

	/** {@inheritDoc} */
	@Override
	@Transactional
	public void execute(WriteLedgerEntriesCommand command) {
		LedgerEntry debit  = factory.createDebit(command.transactionId(), command.sourceWalletId(), command.amount(), command.currency(), command.sourceBalance());
		LedgerEntry credit = factory.createCredit(command.transactionId(), command.destWalletId(), command.amount(), command.currency(), command.destBalance());
		ledgerRepository.save(debit);
		ledgerRepository.save(credit);
	}
}
