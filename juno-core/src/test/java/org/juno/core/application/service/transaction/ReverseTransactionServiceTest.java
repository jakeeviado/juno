/*
 * Juno Core - Payment & Wallet Engine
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
package org.juno.core.application.service.transaction;

import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.transaction.ReverseTransactionCommand;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.application.result.transaction.ReversalTransactionResult;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.exception.transaction.TransactionAlreadyReversedException;
import org.juno.core.domain.exception.transaction.TransactionNotCompletedException;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class ReverseTransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private LedgerRepository ledgerRepository;

    @Mock
    private WriteLedgerEntriesUseCase writeLedgerEntriesUseCase;

    @InjectMocks
    private ReverseTransactionService reverseTransactionService;

    @Captor
    private ArgumentCaptor<WriteLedgerEntriesCommand> ledgerCommandCaptor;

    @Captor
    private ArgumentCaptor<Transaction> transactionCaptor;

    @Nested
    @DisplayName("Successful Reversals")
    class PositiveScenarios {

        @Test
        @DisplayName("Should successfully reverse a completed transaction")
        void reverse_WhenTransactionIsCompleted_ShouldCreateReversalAndLedgerEntries() {
            // Given
            UUID transactionId = UUID.randomUUID();
            UUID sourceWalletId = UUID.randomUUID();
            UUID targetWalletId = UUID.randomUUID();
            BigDecimal amount = new BigDecimal("150.00");
            String currency = "USD";

            Transaction originalTransaction = Transaction.builder()
                    .id(transactionId)
                    .walletId(sourceWalletId)
                    .targetWalletId(targetWalletId)
                    .amount(amount)
                    .currency(currency)
                    .status(TransactionStatus.COMPLETED)
                    .type(TransactionType.TRANSFER)
                    .build();

            UUID reversalId = UUID.randomUUID();
            Transaction mockReversalTransaction = Transaction.builder()
                    .id(reversalId)
                    .walletId(targetWalletId)
                    .targetWalletId(sourceWalletId)
                    .amount(amount)
                    .currency(currency)
                    .status(TransactionStatus.COMPLETED)
                    .type(TransactionType.REVERSAL)
                    .createdAt(Instant.now())
                    .build();

            BigDecimal sourceBalance = new BigDecimal("500.00");
            BigDecimal destBalance = new BigDecimal("1000.00");

            ReverseTransactionCommand command = new ReverseTransactionCommand(transactionId);

            given(transactionRepository.findById(transactionId)).willReturn(Optional.of(originalTransaction));
            given(ledgerRepository.computeBalanceByWalletId(targetWalletId)).willReturn(sourceBalance);
            given(ledgerRepository.computeBalanceByWalletId(sourceWalletId)).willReturn(destBalance);
            given(transactionRepository.save(any(Transaction.class)))
                    .willReturn(mockReversalTransaction) // First call: save reversal
                    .willReturn(originalTransaction);     // Second call: save updated original

            // When
            ReversalTransactionResult result = reverseTransactionService.reverse(command);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.reversalTransactionId()).isEqualTo(reversalId);
            assertThat(result.originalTransactionId()).isEqualTo(transactionId);
            assertThat(result.amount()).isEqualTo(amount);
            assertThat(result.currency()).isEqualTo(currency);
            assertThat(result.type()).isEqualTo(TransactionType.REVERSAL);

            // Verify double-entry ledger command execution
            then(writeLedgerEntriesUseCase).should().execute(ledgerCommandCaptor.capture());
            WriteLedgerEntriesCommand ledgerCommand = ledgerCommandCaptor.getValue();
            assertThat(ledgerCommand.transactionId()).isEqualTo(reversalId);
            assertThat(ledgerCommand.sourceWalletId()).isEqualTo(targetWalletId);
            assertThat(ledgerCommand.destWalletId()).isEqualTo(sourceWalletId);
            assertThat(ledgerCommand.amount()).isEqualTo(amount);
            assertThat(ledgerCommand.currency()).isEqualTo(currency);
            assertThat(ledgerCommand.sourceBalance()).isEqualTo(sourceBalance);
            assertThat(ledgerCommand.destBalance()).isEqualTo(destBalance);

            // Verify original transaction was marked as reversed and saved
            assertThat(originalTransaction.getStatus()).isEqualTo(TransactionStatus.REVERSED);
            then(transactionRepository).should().save(originalTransaction);
        }
    }

    @Nested
    @DisplayName("Failure & Validation Scenarios")
    class NegativeScenarios {

        @Test
        @DisplayName("Should throw EntityNotFoundException when transaction does not exist")
        void reverse_WhenTransactionNotFound_ShouldThrowEntityNotFoundException() {
            // Given
            UUID nonExistentId = UUID.randomUUID();
            ReverseTransactionCommand command = new ReverseTransactionCommand(nonExistentId);

            given(transactionRepository.findById(nonExistentId)).willReturn(Optional.empty());

            // When / Then
            assertThatThrownBy(() -> reverseTransactionService.reverse(command))
                    .isInstanceOf(EntityNotFoundException.class);

            verifyNoInteractions(ledgerRepository);
            verifyNoInteractions(writeLedgerEntriesUseCase);
            then(transactionRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("Should throw TransactionAlreadyReversedException when transaction is already REVERSED")
        void reverse_WhenTransactionAlreadyReversed_ShouldThrowException() {
            // Given
            UUID transactionId = UUID.randomUUID();
            Transaction alreadyReversedTransaction = Transaction.builder()
                    .id(transactionId)
                    .status(TransactionStatus.REVERSED)
                    .build();

            ReverseTransactionCommand command = new ReverseTransactionCommand(transactionId);

            given(transactionRepository.findById(transactionId)).willReturn(Optional.of(alreadyReversedTransaction));

            // When / Then
            assertThatThrownBy(() -> reverseTransactionService.reverse(command))
                    .isInstanceOf(TransactionAlreadyReversedException.class);

            verifyNoInteractions(ledgerRepository);
            verifyNoInteractions(writeLedgerEntriesUseCase);
            then(transactionRepository).should(never()).save(any());
        }

        @Test
        @DisplayName("Should throw TransactionNotCompletedException when transaction status is INITIATED or PENDING")
        void reverse_WhenTransactionNotCompleted_ShouldThrowException() {
            // Given
            UUID transactionId = UUID.randomUUID();
            Transaction pendingTransaction = Transaction.builder()
                    .id(transactionId)
                    .status(TransactionStatus.PENDING)
                    .build();

            ReverseTransactionCommand command = new ReverseTransactionCommand(transactionId);

            given(transactionRepository.findById(transactionId)).willReturn(Optional.of(pendingTransaction));

            // When / Then
            assertThatThrownBy(() -> reverseTransactionService.reverse(command))
                    .isInstanceOf(TransactionNotCompletedException.class);

            verifyNoInteractions(ledgerRepository);
            verifyNoInteractions(writeLedgerEntriesUseCase);
            then(transactionRepository).should(never()).save(any());
        }
    }
}