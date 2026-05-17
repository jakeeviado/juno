package org.watchdogs.juno.application.usecase.transaction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.watchdogs.juno.domain.entity.transaction.Transaction;
import org.watchdogs.juno.domain.enums.transaction.TransactionStatus;
import org.watchdogs.juno.domain.enums.transaction.TransactionType;
import org.watchdogs.juno.domain.exception.transaction.DuplicateIdempotencyKeyException;
import org.watchdogs.juno.domain.port.transaction.TransactionRepository;
import org.watchdogs.juno.domain.validator.transaction.TransactionValidator;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class DepositUseCaseTest {

	private TransactionRepository transactionRepository;
	private TransactionValidator transactionValidator;
	private DepositUseCase useCase;

	@BeforeEach
	void setUp() {
		transactionRepository = mock(TransactionRepository.class);
		transactionValidator  = mock(TransactionValidator.class);
		useCase = new DepositUseCase(transactionRepository, transactionValidator);
		when(transactionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
	}

	@Test
	void savesTransactionWhenIdempotencyKeyIsNew() {
		useCase.deposit(UUID.randomUUID(), new BigDecimal("500.00"), "PHP", UUID.randomUUID().toString());

		verify(transactionRepository, times(1)).save(any());
	}

	@Test
	void throwsDuplicateExceptionWhenIdempotencyKeyExists() {
		String key = "duplicate-key";
		doThrow(new DuplicateIdempotencyKeyException(buildTransaction()))
			   .when(transactionValidator).validateIdempotencyKey(key);

		assertThatThrownBy(() ->
			   useCase.deposit(UUID.randomUUID(), new BigDecimal("500.00"), "PHP", key)
		).isInstanceOf(DuplicateIdempotencyKeyException.class);

		verify(transactionRepository, never()).save(any());
	}

	@Test
	void exceptionCarriesOriginalTransaction() {
		String key = "duplicate-key";
		Transaction existing = buildTransaction();
		doThrow(new DuplicateIdempotencyKeyException(existing))
			   .when(transactionValidator).validateIdempotencyKey(key);

		assertThatThrownBy(() ->
			   useCase.deposit(UUID.randomUUID(), new BigDecimal("500.00"), "PHP", key)
		).isInstanceOf(DuplicateIdempotencyKeyException.class)
			   .extracting(ex -> ((DuplicateIdempotencyKeyException) ex).getOriginalTransaction())
			   .isEqualTo(existing);
	}

	@Test
	void savedTransactionHasCorrectType() {
		ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);

		useCase.deposit(UUID.randomUUID(), new BigDecimal("500.00"), "PHP", UUID.randomUUID().toString());

		verify(transactionRepository).save(captor.capture());
		assertThat(captor.getValue().getType()).isEqualTo(TransactionType.DEPOSIT);
	}

	@Test
	void savedTransactionHasPendingStatus() {
		ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);

		useCase.deposit(UUID.randomUUID(), new BigDecimal("500.00"), "PHP", UUID.randomUUID().toString());

		verify(transactionRepository).save(captor.capture());
		assertThat(captor.getValue().getStatus()).isEqualTo(TransactionStatus.PENDING);
	}

	@Test
	void savedTransactionPreservesAmount() {
		ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
		BigDecimal amount = new BigDecimal("750.00");

		useCase.deposit(UUID.randomUUID(), amount, "PHP", UUID.randomUUID().toString());

		verify(transactionRepository).save(captor.capture());
		assertThat(captor.getValue().getAmount()).isEqualByComparingTo(amount);
	}

	@Test
	void validatorIsCalledWithIdempotencyKey() {
		String key = UUID.randomUUID().toString();

		useCase.deposit(UUID.randomUUID(), new BigDecimal("500.00"), "PHP", key);

		verify(transactionValidator, times(1)).validateIdempotencyKey(key);
	}

	private Transaction buildTransaction() {
		return Transaction.builder()
			   .idempotencyKey("duplicate-key")
			   .walletId(UUID.randomUUID())
			   .type(TransactionType.DEPOSIT)
			   .status(TransactionStatus.PENDING)
			   .amount(new BigDecimal("500.00"))
			   .currency("PHP")
			   .build();
	}
}