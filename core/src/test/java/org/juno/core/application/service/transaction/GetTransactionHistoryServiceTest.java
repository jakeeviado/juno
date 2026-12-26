/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.transaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.juno.core.domain.common.PagedResult;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.model.TransactionFilter;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GetTransactionHistoryServiceTest {

  @Mock private TransactionRepository transactionRepository;

  @InjectMocks private GetTransactionHistoryService service;

  private TransactionFilter query;

  @BeforeEach
  void setUp() {
    query = new TransactionFilter(UUID.randomUUID(), null, null, null, null, 0, 20);
  }

  @Test
  @DisplayName("Should return paginated transactions successfully")
  void getTransactionHistory_Success() {
    Transaction mockTransaction = mock(Transaction.class);
    PagedResult<Transaction> expectedPagedResult =
        new PagedResult<>(List.of(mockTransaction), 0, 20, 1, 1);
    when(transactionRepository.findAll(query)).thenReturn(expectedPagedResult);
    PagedResult<Transaction> result = service.getTransactionHistory(query);
    assertThat(result).isNotNull();
    assertThat(result.content()).hasSize(1);
    assertThat(result.totalElements()).isEqualTo(1);
    verify(transactionRepository, times(1)).findAll(query);
  }

  @Test
  @DisplayName("Should return empty PagedResult when no transactions exist")
  void getTransactionHistory_EmptyList() {
    PagedResult<Transaction> emptyResult = PagedResult.empty(0, 20);
    when(transactionRepository.findAll(query)).thenReturn(emptyResult);
    PagedResult<Transaction> result = service.getTransactionHistory(query);
    assertThat(result).isNotNull();
    assertThat(result.content()).isEmpty();
    assertThat(result.totalElements()).isEqualTo(0);
    verify(transactionRepository, times(1)).findAll(query);
  }
}
