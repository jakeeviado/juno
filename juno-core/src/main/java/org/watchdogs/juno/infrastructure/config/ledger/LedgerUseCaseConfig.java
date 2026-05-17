package org.watchdogs.juno.infrastructure.config.ledger;

import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.watchdogs.juno.application.usecase.ledger.WriteLedgerEntriesUseCase;
import org.watchdogs.juno.domain.factory.ledger.LedgerEntryFactory;
import org.watchdogs.juno.domain.port.ledger.LedgerRepository;
import org.watchdogs.juno.domain.service.ledger.WriteLedgerEntriesService;

@Component
public class LedgerUseCaseConfig {

	@Bean
	public WriteLedgerEntriesService writeLedgerEntriesUseCase(LedgerRepository ledgerRepository, LedgerEntryFactory factory) {
		return new WriteLedgerEntriesUseCase(ledgerRepository, factory);
	}
}
