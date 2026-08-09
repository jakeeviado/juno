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
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.exception.transaction.IdempotencyConflictException;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.domain.validator.transaction.TransactionValidator;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class WithdrawServiceTest {

	private TransactionRepository transactionRepository;
	private TransactionValidator transactionValidator;
	private WithdrawService useCase;

	@BeforeEach
	void setUp() {
		transactionRepository = mock(TransactionRepository.class);
		transactionValidator  = mock(TransactionValidator.class);
		useCase = new WithdrawService(transactionRepository, transactionValidator);
		when(transactionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
	}

	@Test
	void savesTransactionWhenIdempotencyKeyIsNew() {
		useCase.withdraw(UUID.randomUUID(), new BigDecimal("200.00"), "PHP", UUID.randomUUID().toString());

		verify(transactionRepository, times(1)).save(any());
	}

	@Test
	void throwsDuplicateExceptionWhenIdempotencyKeyExists() {
		String key = "duplicate-key";
		doThrow(new IdempotencyConflictException())
			   .when(transactionValidator).validateIdempotencyKey(key);

		assertThatThrownBy(() ->
			   useCase.withdraw(UUID.randomUUID(), new BigDecimal("200.00"), "PHP", key)
		).isInstanceOf(IdempotencyConflictException.class);

		verify(transactionRepository, never()).save(any());
	}

	@Test
	void exceptionCarriesOriginalTransaction() {
		String key = "duplicate-key";
		Transaction existing = buildTransaction();
		doThrow(new IdempotencyConflictException(existing)).when(transactionValidator).validateIdempotencyKey(key);

		assertThatThrownBy(() ->
				useCase.withdraw(UUID.randomUUID(), new BigDecimal("200.00"), "PHP", key))
				.isInstanceOf(IdempotencyConflictException.class)
				.extracting(ex -> ((IdempotencyConflictException) ex).getOriginalTransaction())
				.isEqualTo(existing);
	}

	@Test
	void savedTransactionHasCorrectType() {
		ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);

		useCase.withdraw(UUID.randomUUID(), new BigDecimal("200.00"), "PHP", UUID.randomUUID().toString());

		verify(transactionRepository).save(captor.capture());
		assertThat(captor.getValue().getType()).isEqualTo(TransactionType.WITHDRAWAL);
	}

	@Test
	void savedTransactionHasPendingStatus() {
		ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);

		useCase.withdraw(UUID.randomUUID(), new BigDecimal("200.00"), "PHP", UUID.randomUUID().toString());

		verify(transactionRepository).save(captor.capture());
		assertThat(captor.getValue().getStatus()).isEqualTo(TransactionStatus.PENDING);
	}

	@Test
	void savedTransactionPreservesAmount() {
		ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
		BigDecimal amount = new BigDecimal("350.00");

		useCase.withdraw(UUID.randomUUID(), amount, "PHP", UUID.randomUUID().toString());

		verify(transactionRepository).save(captor.capture());
		assertThat(captor.getValue().getAmount()).isEqualByComparingTo(amount);
	}

	@Test
	void validatorIsCalledWithIdempotencyKey() {
		String key = UUID.randomUUID().toString();

		useCase.withdraw(UUID.randomUUID(), new BigDecimal("200.00"), "PHP", key);

		verify(transactionValidator, times(1)).validateIdempotencyKey(key);
	}

	private Transaction buildTransaction() {
		return Transaction.builder()
			   .idempotencyKey("duplicate-key")
			   .walletId(UUID.randomUUID())
			   .type(TransactionType.WITHDRAWAL)
			   .status(TransactionStatus.PENDING)
			   .amount(new BigDecimal("200.00"))
			   .currency("PHP")
			   .build();
	}
}