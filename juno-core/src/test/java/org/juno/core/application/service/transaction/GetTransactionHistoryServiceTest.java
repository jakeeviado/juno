package org.juno.core.application.service.transaction;

import org.juno.core.domain.common.PagedResult;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.infrastructure.web.dto.transaction.request.TransactionFilterQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetTransactionHistoryServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private GetTransactionHistoryService service;

    private TransactionFilterQuery query;

    @BeforeEach
    void setUp() {
        query = new TransactionFilterQuery(
                UUID.randomUUID(),
                null, null, null, null,
                0, 20
        );
    }

    @Test
    @DisplayName("Should return paginated transactions successfully")
    void getTransactionHistory_Success() {
        Transaction mockTransaction = mock(Transaction.class);
        PagedResult<Transaction> expectedPagedResult = new PagedResult<>(
                List.of(mockTransaction), 0, 20, 1, 1
        );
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