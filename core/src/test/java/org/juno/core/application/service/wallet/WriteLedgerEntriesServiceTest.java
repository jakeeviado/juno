/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.wallet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.factory.ledger.LedgerEntryFactory;
import org.juno.core.application.service.ledger.WriteLedgerEntriesService;
import org.juno.core.domain.entity.ledger.LedgerEntry;
import org.juno.core.domain.enums.ledger.LedgerEntryType;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.mockito.ArgumentCaptor;

class WriteLedgerEntriesServiceTest {

  private LedgerRepository ledgerRepository;
  private WriteLedgerEntriesService useCase;

  @BeforeEach
  void setUp() {
    ledgerRepository = mock(LedgerRepository.class);
    useCase = new WriteLedgerEntriesService(ledgerRepository, new LedgerEntryFactory());
    when(ledgerRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
  }

  @Test
  void writesExactlyTwoEntries() {
    useCase.execute(
        buildCommand(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "500.00",
            new BigDecimal("1000.00"),
            new BigDecimal("200.00")));

    verify(ledgerRepository, times(2)).save(any());
  }

  @Test
  void firstEntryIsDebit_secondIsCredit() {
    ArgumentCaptor<LedgerEntry> captor = ArgumentCaptor.forClass(LedgerEntry.class);

    useCase.execute(
        buildCommand(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "250.00",
            new BigDecimal("1000.00"),
            new BigDecimal("500.00")));

    verify(ledgerRepository, times(2)).save(captor.capture());
    List<LedgerEntry> entries = captor.getAllValues();

    assertThat(entries.get(0).getType()).isEqualTo(LedgerEntryType.DEBIT);
    assertThat(entries.get(1).getType()).isEqualTo(LedgerEntryType.CREDIT);
  }

  @Test
  void debitReducesSourceBalance() {
    ArgumentCaptor<LedgerEntry> captor = ArgumentCaptor.forClass(LedgerEntry.class);

    useCase.execute(
        buildCommand(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "300.00",
            new BigDecimal("1000.00"),
            BigDecimal.ZERO));

    verify(ledgerRepository, times(2)).save(captor.capture());
    LedgerEntry debit = captor.getAllValues().getFirst();

    assertThat(debit.getBalanceBefore()).isEqualByComparingTo("1000.00");
    assertThat(debit.getBalanceAfter()).isEqualByComparingTo("700.00");
  }

  @Test
  void creditIncreasesDestBalance() {
    ArgumentCaptor<LedgerEntry> captor = ArgumentCaptor.forClass(LedgerEntry.class);

    useCase.execute(
        buildCommand(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "300.00",
            new BigDecimal("1000.00"),
            new BigDecimal("200.00")));

    verify(ledgerRepository, times(2)).save(captor.capture());
    LedgerEntry credit = captor.getAllValues().get(1);

    assertThat(credit.getBalanceBefore()).isEqualByComparingTo("200.00");
    assertThat(credit.getBalanceAfter()).isEqualByComparingTo("500.00");
  }

  @Test
  void debitAndCreditAmountsAreEqual() {
    ArgumentCaptor<LedgerEntry> captor = ArgumentCaptor.forClass(LedgerEntry.class);

    useCase.execute(
        buildCommand(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "150.00",
            new BigDecimal("500.00"),
            new BigDecimal("100.00")));

    verify(ledgerRepository, times(2)).save(captor.capture());
    List<LedgerEntry> entries = captor.getAllValues();

    assertThat(entries.get(0).getAmount()).isEqualByComparingTo(entries.get(1).getAmount());
  }

  private WriteLedgerEntriesCommand buildCommand(
      UUID sourceWalletId,
      UUID destWalletId,
      String amount,
      BigDecimal sourceBalance,
      BigDecimal destBalance) {
    return new WriteLedgerEntriesCommand(
        UUID.randomUUID(),
        sourceWalletId,
        destWalletId,
        new BigDecimal(amount),
        "PHP",
        sourceBalance,
        destBalance);
  }
}
