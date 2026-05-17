package org.watchdogs.juno.application.usecase.wallet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.watchdogs.juno.application.command.ledger.WriteLedgerEntriesCommand;
import org.watchdogs.juno.application.usecase.ledger.WriteLedgerEntriesUseCase;
import org.watchdogs.juno.domain.entity.ledger.LedgerEntry;
import org.watchdogs.juno.domain.enums.ledger.LedgerEntryType;
import org.watchdogs.juno.domain.factory.ledger.LedgerEntryFactory;
import org.watchdogs.juno.domain.port.ledger.LedgerRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class WriteLedgerEntriesUseCaseTest {

	private LedgerRepository ledgerRepository;
	private WriteLedgerEntriesUseCase useCase;

	@BeforeEach
	void setUp() {
		ledgerRepository = mock(LedgerRepository.class);
		useCase = new WriteLedgerEntriesUseCase(ledgerRepository, new LedgerEntryFactory());
		when(ledgerRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
	}

	@Test
	void writesExactlyTwoEntries() {
		useCase.execute(buildCommand(
			   UUID.randomUUID(), UUID.randomUUID(),
			   "500.00", new BigDecimal("1000.00"), new BigDecimal("200.00")
		));

		verify(ledgerRepository, times(2)).save(any());
	}

	@Test
	void firstEntryIsDebit_secondIsCredit() {
		ArgumentCaptor<LedgerEntry> captor = ArgumentCaptor.forClass(LedgerEntry.class);

		useCase.execute(buildCommand(
			   UUID.randomUUID(), UUID.randomUUID(),
			   "250.00", new BigDecimal("1000.00"), new BigDecimal("500.00")
		));

		verify(ledgerRepository, times(2)).save(captor.capture());
		List<LedgerEntry> entries = captor.getAllValues();

		assertThat(entries.get(0).getType()).isEqualTo(LedgerEntryType.DEBIT);
		assertThat(entries.get(1).getType()).isEqualTo(LedgerEntryType.CREDIT);
	}

	@Test
	void debitReducesSourceBalance() {
		ArgumentCaptor<LedgerEntry> captor = ArgumentCaptor.forClass(LedgerEntry.class);

		useCase.execute(buildCommand(
			   UUID.randomUUID(), UUID.randomUUID(),
			   "300.00", new BigDecimal("1000.00"), BigDecimal.ZERO
		));

		verify(ledgerRepository, times(2)).save(captor.capture());
		LedgerEntry debit = captor.getAllValues().getFirst();

		assertThat(debit.getBalanceBefore()).isEqualByComparingTo("1000.00");
		assertThat(debit.getBalanceAfter()).isEqualByComparingTo("700.00");
	}

	@Test
	void creditIncreasesDestBalance() {
		ArgumentCaptor<LedgerEntry> captor = ArgumentCaptor.forClass(LedgerEntry.class);

		useCase.execute(buildCommand(
			   UUID.randomUUID(), UUID.randomUUID(),
			   "300.00", new BigDecimal("1000.00"), new BigDecimal("200.00")
		));

		verify(ledgerRepository, times(2)).save(captor.capture());
		LedgerEntry credit = captor.getAllValues().get(1);

		assertThat(credit.getBalanceBefore()).isEqualByComparingTo("200.00");
		assertThat(credit.getBalanceAfter()).isEqualByComparingTo("500.00");
	}

	@Test
	void debitAndCreditAmountsAreEqual() {
		ArgumentCaptor<LedgerEntry> captor = ArgumentCaptor.forClass(LedgerEntry.class);

		useCase.execute(buildCommand(
			   UUID.randomUUID(), UUID.randomUUID(),
			   "150.00", new BigDecimal("500.00"), new BigDecimal("100.00")
		));

		verify(ledgerRepository, times(2)).save(captor.capture());
		List<LedgerEntry> entries = captor.getAllValues();

		assertThat(entries.get(0).getAmount())
			   .isEqualByComparingTo(entries.get(1).getAmount());
	}

	private WriteLedgerEntriesCommand buildCommand(
		   UUID sourceWalletId,
		   UUID destWalletId,
		   String amount,
		   BigDecimal sourceBalance,
		   BigDecimal destBalance)
	{
		return new WriteLedgerEntriesCommand(
			   UUID.randomUUID(),
			   sourceWalletId,
			   destWalletId,
			   new BigDecimal(amount),
			   "PHP",
			   sourceBalance,
			   destBalance
		);
	}
}