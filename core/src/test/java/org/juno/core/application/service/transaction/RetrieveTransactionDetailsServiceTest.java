/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.transaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.exception.transaction.TransactionNotFound;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RetrieveTransactionDetailsServiceTest {

  @Mock private TransactionRepository transactionRepository;

  @InjectMocks private RetrieveTransactionDetailsService service;

  private UUID transactionId;
  private Transaction mockTransaction;

  @BeforeEach
  void setUp() {
    transactionId = UUID.randomUUID();
    mockTransaction = mock(Transaction.class);
  }

  @Test
  @DisplayName("Should return Transaction when valid transactionId exists")
  void getTransactionDetails_Success() {
    when(transactionRepository.findById(transactionId)).thenReturn(Optional.of(mockTransaction));
    Transaction result = service.getTransactionDetails(transactionId);
    assertThat(result).isNotNull().isEqualTo(mockTransaction);
    verify(transactionRepository, times(1)).findById(transactionId);
  }

  @Test
  @DisplayName("Should throw TransactionNotFound when transactionId does not exist")
  void getTransactionDetails_NotFound_ThrowsException() {
    when(transactionRepository.findById(transactionId)).thenReturn(Optional.empty());
    assertThatThrownBy(() -> service.getTransactionDetails(transactionId))
        .isInstanceOf(TransactionNotFound.class);
    verify(transactionRepository, times(1)).findById(transactionId);
  }
}
