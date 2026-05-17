package org.watchdogs.juno.application.usecase.ledger;

import org.springframework.transaction.annotation.Transactional;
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
public class WriteLedgerEntriesUseCase implements WriteLedgerEntriesService {

	private final LedgerRepository ledgerRepository;
	private final LedgerEntryFactory factory;

	public WriteLedgerEntriesUseCase(LedgerRepository ledgerRepository, LedgerEntryFactory factory) {
		this.ledgerRepository = ledgerRepository;
		this.factory = factory;
	}

	/**
	 * @param transactionId   the parent transaction
	 * @param sourceWalletId  wallet being debited
	 * @param destWalletId    wallet being credited
	 * @param amount          transfer amount (must be positive)
	 * @param currency        ISO currency code
	 * @param sourceBalance   current balance of source wallet before write
	 * @param destBalance     current balance of destination wallet before write
	 */
	@Transactional
	public void execute(UUID transactionId, UUID sourceWalletId, UUID destWalletId,
	                    BigDecimal amount,  String currency,     BigDecimal sourceBalance,
	                    BigDecimal destBalance)
	{
		LedgerEntry debit = factory.createDebit(transactionId, sourceWalletId, amount, currency, sourceBalance);
		LedgerEntry credit = factory.createCredit(transactionId, destWalletId, amount, currency, destBalance);
		ledgerRepository.save(debit);
		ledgerRepository.save(credit);
	}
}
