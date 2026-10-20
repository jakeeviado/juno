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
import org.mockito.ArgumentCaptor;
import org.juno.core.application.command.fee.FeeCalculationContext;
import org.juno.core.application.command.transaction.WithdrawCommand;
import org.juno.core.application.port.in.fee.FeeCalculationUseCase;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.exception.transaction.IdempotencyConflictException;
import org.juno.core.domain.port.client.gateway.PaymentGatewayClient;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.application.validator.transaction.TransactionValidator;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class WithdrawServiceTest {

    private TransactionRepository transactionRepository;
    private FeeCalculationUseCase feeCalculationUseCase;
    private TransactionValidator transactionValidator;
    private WithdrawService useCase;

    @BeforeEach
    void setUp() {
        transactionRepository = mock(TransactionRepository.class);
        LedgerRepository ledgerRepository = mock(LedgerRepository.class);
        PaymentGatewayClient paymentGatewayClient = mock(PaymentGatewayClient.class);
        feeCalculationUseCase = mock(FeeCalculationUseCase.class);
        transactionValidator = mock(TransactionValidator.class);

        useCase = new WithdrawService(
                transactionRepository,
                ledgerRepository,
                feeCalculationUseCase,
                paymentGatewayClient,
                transactionValidator
        );

        when(transactionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(ledgerRepository.computeBalanceByWalletId(any())).thenReturn(new BigDecimal("1000.00"));
        when(paymentGatewayClient.getProvider(anyString())).thenReturn(PaymentGatewayProvider.PAYMONGO);
        when(paymentGatewayClient.createPaymentIntent(any(), any(), any())).thenReturn("payout-ref-123");
        when(feeCalculationUseCase.calculateFee(any())).thenReturn(new BigDecimal("15.00"));
    }

    @Test
    void savesTransactionWhenIdempotencyKeyIsNew() {
        useCase.withdraw(buildCommand("200.00", UUID.randomUUID().toString()));

        verify(transactionRepository, times(1)).save(any());
    }

    @Test
    void throwsDuplicateExceptionWhenIdempotencyKeyExists() {
        String key = "duplicate-key";
        doThrow(new IdempotencyConflictException())
                .when(transactionValidator).validateIdempotencyKey(key);

        assertThatThrownBy(() ->
                useCase.withdraw(buildCommand("200.00", key))
        ).isInstanceOf(IdempotencyConflictException.class);

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void exceptionCarriesOriginalTransaction() {
        String key = "duplicate-key";
        Transaction existing = buildTransaction();
        doThrow(new IdempotencyConflictException(existing)).when(transactionValidator).validateIdempotencyKey(key);

        assertThatThrownBy(() ->
                useCase.withdraw(buildCommand("200.00", key)))
                .isInstanceOf(IdempotencyConflictException.class)
                .extracting(ex -> ((IdempotencyConflictException) ex).getOriginalTransaction())
                .isEqualTo(existing);
    }

    @Test
    void savedTransactionHasCorrectType() {
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);

        useCase.withdraw(buildCommand("200.00", UUID.randomUUID().toString()));

        verify(transactionRepository).save(captor.capture());
        assertThat(captor.getValue().getType()).isEqualTo(TransactionType.WITHDRAWAL);
    }

    @Test
    void savedTransactionHasPendingStatus() {
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);

        useCase.withdraw(buildCommand("200.00", UUID.randomUUID().toString()));

        verify(transactionRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(TransactionStatus.PENDING);
    }

    @Test
    void savedTransactionPreservesAmount() {
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        BigDecimal amount = new BigDecimal("350.00");

        useCase.withdraw(buildCommand(amount, UUID.randomUUID().toString()));

        verify(transactionRepository).save(captor.capture());
        assertThat(captor.getValue().getAmount()).isEqualByComparingTo(amount);
    }

    @Test
    void savedTransactionHasCalculatedFeeAmountAndGatewayProvider() {
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);

        useCase.withdraw(buildCommand("200.00", UUID.randomUUID().toString()));

        verify(transactionRepository).save(captor.capture());
        Transaction saved = captor.getValue();

        assertThat(saved.getFeeAmount()).isEqualByComparingTo(new BigDecimal("15.00"));
        assertThat(saved.getGatewayProvider()).isEqualTo("paymongo");
        assertThat(saved.getGatewayReference()).isEqualTo("payout-ref-123");
    }

    @Test
    void feeCalculationServiceIsCalledWithCorrectContext() {
        ArgumentCaptor<FeeCalculationContext> captor = ArgumentCaptor.forClass(FeeCalculationContext.class);
        WithdrawCommand command = buildCommand("200.00", UUID.randomUUID().toString());

        useCase.withdraw(command);

        verify(feeCalculationUseCase).calculateFee(captor.capture());
        FeeCalculationContext context = captor.getValue();

        assertThat(context.gateway()).isEqualTo(PaymentGatewayProvider.PAYMONGO);
        assertThat(context.paymentMethod()).isEqualTo("bank_transfer");
        assertThat(context.transactionType()).isEqualTo(TransactionType.WITHDRAWAL);
        assertThat(context.amount()).isEqualByComparingTo(command.amount());
        assertThat(context.currency()).isEqualTo("PHP");
    }

    @Test
    void validatorIsCalledForValidationsAndSufficientFundsIncludingFee() {
        WithdrawCommand command = buildCommand("200.00", UUID.randomUUID().toString());

        useCase.withdraw(command);

        verify(transactionValidator, times(1)).validateIdempotencyKey(command.idempotencyKey());
        verify(transactionValidator, times(1)).validateWalletActive(command.walletId());
        verify(transactionValidator, times(1)).validatePositiveAmount(command.amount());

        // Validates that balance covers principal ($200.00) + fee ($15.00) = $215.00
        verify(transactionValidator, times(1)).validateSufficientFunds(
                new BigDecimal("1000.00"),
                new BigDecimal("215.00")
        );
    }

    private WithdrawCommand buildCommand(String amount, String idempotencyKey) {
        return buildCommand(new BigDecimal(amount), idempotencyKey);
    }

    private WithdrawCommand buildCommand(BigDecimal amount, String idempotencyKey) {
        return new WithdrawCommand(UUID.randomUUID(), amount, "PHP", idempotencyKey, "bank_transfer");
    }

    private Transaction buildTransaction() {
        return Transaction.builder()
				.idempotencyKey("duplicate-key")
                .walletId(UUID.randomUUID())
                .type(TransactionType.WITHDRAWAL)
                .status(TransactionStatus.PENDING)
                .amount(new BigDecimal("200.00"))
                .feeAmount(new BigDecimal("15.00"))
                .currency("PHP")
                .gatewayProvider("paymongo")
                .build();
    }
}