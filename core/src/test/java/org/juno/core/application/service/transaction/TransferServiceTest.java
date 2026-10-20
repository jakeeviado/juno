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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.juno.core.application.command.fee.FeeCalculationContext;
import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.transaction.TransferCommand;
import org.juno.core.application.port.in.fee.FeeCalculationUseCase;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.event.transaction.PaymentCompletedEvent;
import org.juno.core.domain.exception.transaction.IdempotencyConflictException;
import org.juno.core.domain.exception.transaction.InsufficientFundsException;
import org.juno.core.domain.exception.wallet.SameWalletTransferException;
import org.juno.core.domain.exception.wallet.WalletCurrencyMismatchException;
import org.juno.core.domain.exception.wallet.WalletNotActiveException;
import org.juno.core.domain.exception.wallet.WalletNotFoundException;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.application.validator.transaction.TransactionValidator;
import org.juno.core.infrastructure.messaging.PaymentEventPublisher;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class TransferServiceTest {

    private TransactionRepository transactionRepository;
    private LedgerRepository ledgerRepository;
    private WriteLedgerEntriesUseCase writeLedgerEntriesUseCase;
    private FeeCalculationUseCase feeCalculationUseCase;
    private TransactionValidator transactionValidator;
    private PaymentEventPublisher eventPublisher;
    private TransferService useCase;

    @BeforeEach
    void setUp() {
        transactionRepository = mock(TransactionRepository.class);
        ledgerRepository = mock(LedgerRepository.class);
        writeLedgerEntriesUseCase = mock(WriteLedgerEntriesUseCase.class);
        feeCalculationUseCase = mock(FeeCalculationUseCase.class);
        transactionValidator = mock(TransactionValidator.class);
        eventPublisher = mock(PaymentEventPublisher.class);

        useCase = new TransferService(
                transactionRepository,
                ledgerRepository,
                writeLedgerEntriesUseCase,
                feeCalculationUseCase,
                transactionValidator,
                eventPublisher
        );

        when(transactionRepository.save(any())).thenAnswer(inv -> {
            Transaction t = inv.getArgument(0);
            var field = Transaction.class.getDeclaredField("id");
            field.setAccessible(true);
            if (field.get(t) == null) {
                field.set(t, UUID.randomUUID());
            }
            return t;
        });

        when(ledgerRepository.computeBalanceByWalletId(any()))
                .thenReturn(new BigDecimal("1000.00"));

        when(feeCalculationUseCase.calculateFee(any())).thenReturn(BigDecimal.ZERO);
    }

    @Test
    void savesTransactionAndWritesLedgerEntries() {
        useCase.transfer(buildCommand(UUID.randomUUID(), UUID.randomUUID(), "100.00", UUID.randomUUID().toString()));

        verify(transactionRepository, times(2)).save(any()); // PENDING + COMPLETED
        verify(writeLedgerEntriesUseCase, times(1)).execute(any(WriteLedgerEntriesCommand.class));
    }

    @Test
    void throwsDuplicateExceptionWhenIdempotencyKeyExists() {
        String key = "duplicate-key";
        doThrow(new IdempotencyConflictException())
                .when(transactionValidator).validateIdempotencyKey(key);

        assertThatThrownBy(() ->
                useCase.transfer(buildCommand(UUID.randomUUID(), UUID.randomUUID(), "100.00", key))
        ).isInstanceOf(IdempotencyConflictException.class);

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void throwsWhenSameWallet() {
        UUID walletId = UUID.randomUUID();
        doThrow(new SameWalletTransferException())
                .when(transactionValidator).validateNotSameWallet(walletId, walletId);

        assertThatThrownBy(() ->
                useCase.transfer(buildCommand(walletId, walletId, "100.00", UUID.randomUUID().toString()))
        ).isInstanceOf(SameWalletTransferException.class);

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void throwsWhenCurrencyMismatch() {
        UUID sourceId = UUID.randomUUID();
        UUID targetId = UUID.randomUUID();
        doThrow(new WalletCurrencyMismatchException())
                .when(transactionValidator).validateCurrencyMatch(sourceId, targetId);

        assertThatThrownBy(() ->
                useCase.transfer(buildCommand(sourceId, targetId, "100.00", UUID.randomUUID().toString()))
        ).isInstanceOf(WalletCurrencyMismatchException.class);

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void throwsWhenSourceWalletNotFound() {
        UUID sourceId = UUID.randomUUID();
        doThrow(new WalletNotFoundException())
                .when(transactionValidator).validateWalletActive(sourceId);

        assertThatThrownBy(() ->
                useCase.transfer(buildCommand(sourceId, UUID.randomUUID(), "100.00", UUID.randomUUID().toString()))
        ).isInstanceOf(WalletNotFoundException.class);

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void throwsWhenInsufficientFunds() {
        UUID sourceId = UUID.randomUUID();
        BigDecimal balance = new BigDecimal("50.00");
        BigDecimal amount = new BigDecimal("100.00");
        when(ledgerRepository.computeBalanceByWalletId(sourceId)).thenReturn(balance);
        doThrow(new InsufficientFundsException())
                .when(transactionValidator).validateSufficientFunds(balance, amount);

        assertThatThrownBy(() ->
                useCase.transfer(buildCommand(sourceId, UUID.randomUUID(), "100.00", UUID.randomUUID().toString()))
        ).isInstanceOf(InsufficientFundsException.class);

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void savedTransactionHasCorrectType() {
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);

        useCase.transfer(buildCommand(UUID.randomUUID(), UUID.randomUUID(), "100.00", UUID.randomUUID().toString()));

        verify(transactionRepository, times(2)).save(captor.capture());
        assertThat(captor.getAllValues().getFirst().getType()).isEqualTo(TransactionType.TRANSFER);
    }

    @Test
    void transactionIsCompletedAfterLedgerWrite() {
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);

        useCase.transfer(buildCommand(UUID.randomUUID(), UUID.randomUUID(), "100.00", UUID.randomUUID().toString()));

        verify(transactionRepository, times(2)).save(captor.capture());
        assertThat(captor.getAllValues().get(1).getStatus()).isEqualTo(TransactionStatus.COMPLETED);
    }

    @Test
    void savedTransactionPreservesSourceAndTargetWallets() {
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        UUID sourceWalletId = UUID.randomUUID();
        UUID targetWalletId = UUID.randomUUID();

        useCase.transfer(buildCommand(sourceWalletId, targetWalletId, "100.00", UUID.randomUUID().toString()));

        verify(transactionRepository, times(2)).save(captor.capture());
        assertThat(captor.getAllValues().getFirst().getWalletId()).isEqualTo(sourceWalletId);
        assertThat(captor.getAllValues().getFirst().getTargetWalletId()).isEqualTo(targetWalletId);
    }

    @Test
    void savedTransactionPreservesAmount() {
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        BigDecimal amount = new BigDecimal("999.00");
        when(ledgerRepository.computeBalanceByWalletId(any())).thenReturn(new BigDecimal("9999.00"));

        useCase.transfer(buildCommand(UUID.randomUUID(), UUID.randomUUID(), "999.00", UUID.randomUUID().toString()));

        verify(transactionRepository, times(2)).save(captor.capture());
        assertThat(captor.getAllValues().getFirst().getAmount()).isEqualByComparingTo(amount);
    }

    @Test
    void savedTransactionHasCalculatedFeeAmount() {
        BigDecimal fee = new BigDecimal("5.00");
        when(feeCalculationUseCase.calculateFee(any())).thenReturn(fee);

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        useCase.transfer(buildCommand(UUID.randomUUID(), UUID.randomUUID(), "100.00", UUID.randomUUID().toString()));

        verify(transactionRepository, times(2)).save(captor.capture());
        assertThat(captor.getAllValues().getFirst().getFeeAmount()).isEqualByComparingTo(fee);
    }

    @Test
    void feeCalculationServiceIsCalledWithCorrectContext() {
        ArgumentCaptor<FeeCalculationContext> captor = ArgumentCaptor.forClass(FeeCalculationContext.class);
        TransferCommand command = buildCommand(UUID.randomUUID(), UUID.randomUUID(), "100.00", UUID.randomUUID().toString());

        useCase.transfer(command);

        verify(feeCalculationUseCase).calculateFee(captor.capture());
        FeeCalculationContext context = captor.getValue();

        assertThat(context.gateway()).isNull();
        assertThat(context.paymentMethod()).isEqualTo("INTERNAL");
        assertThat(context.transactionType()).isEqualTo(TransactionType.TRANSFER);
        assertThat(context.amount()).isEqualByComparingTo(command.amount());
        assertThat(context.currency()).isEqualTo("PHP");
    }

    @Test
    void validatesSufficientFundsIncludingFee() {
        UUID sourceId = UUID.randomUUID();
        BigDecimal balance = new BigDecimal("100.00");
        BigDecimal amount = new BigDecimal("90.00");
        BigDecimal fee = new BigDecimal("15.00"); // total = 105.00 > 100.00

        when(ledgerRepository.computeBalanceByWalletId(sourceId)).thenReturn(balance);
        when(feeCalculationUseCase.calculateFee(any())).thenReturn(fee);

        useCase.transfer(buildCommand(sourceId, UUID.randomUUID(), "90.00", UUID.randomUUID().toString()));

        // Total debit validated should be 90.00 + 15.00 = 105.00
        verify(transactionValidator).validateSufficientFunds(balance, new BigDecimal("105.00"));
    }

    @Test
    void validatorIsCalledWithIdempotencyKey() {
        String key = UUID.randomUUID().toString();

        useCase.transfer(buildCommand(UUID.randomUUID(), UUID.randomUUID(), "100.00", key));

        verify(transactionValidator, times(1)).validateIdempotencyKey(key);
    }

    @Test
    void allValidatorsAreCalledInOrder() {
        UUID sourceId = UUID.randomUUID();
        UUID targetId = UUID.randomUUID();
        String key = UUID.randomUUID().toString();

        useCase.transfer(buildCommand(sourceId, targetId, "100.00", key));

        var inOrder = inOrder(transactionValidator);
        inOrder.verify(transactionValidator).validateIdempotencyKey(key);
        inOrder.verify(transactionValidator).validateNotSameWallet(sourceId, targetId);
        inOrder.verify(transactionValidator).validateCurrencyMatch(sourceId, targetId);
        inOrder.verify(transactionValidator).validateWalletActive(sourceId);
        inOrder.verify(transactionValidator).validateWalletActive(targetId);
        inOrder.verify(transactionValidator).validatePositiveAmount(new BigDecimal("100.00"));
        inOrder.verify(transactionValidator).validateSufficientFunds(any(), any());
    }

    @Test
    void throwsWhenTargetWalletNotFound() {
        UUID targetId = UUID.randomUUID();
        doThrow(new WalletNotFoundException())
                .when(transactionValidator).validateWalletActive(targetId);

        assertThatThrownBy(() ->
                useCase.transfer(buildCommand(UUID.randomUUID(), targetId, "100.00", UUID.randomUUID().toString()))
        ).isInstanceOf(WalletNotFoundException.class);

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void exceptionCarriesOriginalTransaction() {
        String key = "duplicate-key";
        Transaction existing = buildTransaction();
        doThrow(new IdempotencyConflictException(existing)).when(transactionValidator).validateIdempotencyKey(key);

        assertThatThrownBy(() -> useCase.transfer(buildCommand(UUID.randomUUID(), UUID.randomUUID(), "100.00", key)))
                .isInstanceOf(IdempotencyConflictException.class)
                .extracting(ex -> ((IdempotencyConflictException) ex).getOriginalTransaction())
                .isEqualTo(existing);
    }

    @Test
    void ledgerIsNotWrittenWhenSameWallet() {
        UUID walletId = UUID.randomUUID();
        doThrow(new SameWalletTransferException())
                .when(transactionValidator).validateNotSameWallet(walletId, walletId);

        assertThatThrownBy(() ->
                useCase.transfer(buildCommand(walletId, walletId, "100.00", UUID.randomUUID().toString()))
        ).isInstanceOf(SameWalletTransferException.class);

        verify(writeLedgerEntriesUseCase, never()).execute(any());
    }

    @Test
    void ledgerIsNotWrittenWhenInsufficientFunds() {
        UUID sourceId = UUID.randomUUID();
        BigDecimal balance = new BigDecimal("50.00");
        BigDecimal amount = new BigDecimal("100.00");
        when(ledgerRepository.computeBalanceByWalletId(sourceId)).thenReturn(balance);
        doThrow(new InsufficientFundsException())
                .when(transactionValidator).validateSufficientFunds(balance, amount);

        assertThatThrownBy(() ->
                useCase.transfer(buildCommand(sourceId, UUID.randomUUID(), "100.00", UUID.randomUUID().toString()))
        ).isInstanceOf(InsufficientFundsException.class);

        verify(writeLedgerEntriesUseCase, never()).execute(any());
    }

    @Test
    void ledgerIsNotWrittenWhenCurrencyMismatch() {
        UUID sourceId = UUID.randomUUID();
        UUID targetId = UUID.randomUUID();
        doThrow(new WalletCurrencyMismatchException())
                .when(transactionValidator).validateCurrencyMatch(sourceId, targetId);

        assertThatThrownBy(() ->
                useCase.transfer(buildCommand(sourceId, targetId, "100.00", UUID.randomUUID().toString()))
        ).isInstanceOf(WalletCurrencyMismatchException.class);

        verify(writeLedgerEntriesUseCase, never()).execute(any());
    }

    @Test
    void throwsWhenSourceWalletFrozenOrClosed() {
        UUID sourceId = UUID.randomUUID();
        doThrow(new WalletNotActiveException())
                .when(transactionValidator).validateWalletActive(sourceId);

        assertThatThrownBy(() ->
                useCase.transfer(buildCommand(sourceId, UUID.randomUUID(), "100.00", UUID.randomUUID().toString()))
        ).isInstanceOf(WalletNotActiveException.class);

        verify(transactionRepository, never()).save(any());
        verify(writeLedgerEntriesUseCase, never()).execute(any());
    }

    @Test
    void throwsWhenTargetWalletFrozenOrClosed() {
        UUID targetId = UUID.randomUUID();
        doThrow(new WalletNotActiveException())
                .when(transactionValidator).validateWalletActive(targetId);

        assertThatThrownBy(() ->
                useCase.transfer(buildCommand(UUID.randomUUID(), targetId, "100.00", UUID.randomUUID().toString()))
        ).isInstanceOf(WalletNotActiveException.class);

        verify(transactionRepository, never()).save(any());
        verify(writeLedgerEntriesUseCase, never()).execute(any());
    }

    @Test
    void publishesPaymentCompletedEventAfterSuccessfulTransfer() {
        ArgumentCaptor<PaymentCompletedEvent> captor = ArgumentCaptor.forClass(PaymentCompletedEvent.class);

        useCase.transfer(buildCommand(UUID.randomUUID(), UUID.randomUUID(), "100.00", UUID.randomUUID().toString()));

        verify(eventPublisher, times(1)).publishPaymentCompleted(captor.capture());
        assertThat(captor.getValue().transactionId()).isNotNull();
    }

    @Test
    void doesNotPublishEventWhenValidationFails() {
        doThrow(new InsufficientFundsException())
                .when(transactionValidator).validateSufficientFunds(any(), any());

        assertThatThrownBy(() ->
                useCase.transfer(buildCommand(UUID.randomUUID(), UUID.randomUUID(), "100.00", UUID.randomUUID().toString()))
        ).isInstanceOf(InsufficientFundsException.class);

        verify(eventPublisher, never()).publishPaymentCompleted(any());
    }

    private TransferCommand buildCommand(UUID sourceWalletId, UUID targetWalletId, String amount, String idempotencyKey) {
        return new TransferCommand(sourceWalletId, targetWalletId, new BigDecimal(amount), "PHP", idempotencyKey);
    }

    private Transaction buildTransaction() {
        return Transaction.builder()
                .idempotencyKey("duplicate-key")
                .walletId(UUID.randomUUID())
                .targetWalletId(UUID.randomUUID())
                .type(TransactionType.TRANSFER)
                .status(TransactionStatus.PENDING)
                .amount(new BigDecimal("100.00"))
                .currency("PHP")
                .build();
    }
}