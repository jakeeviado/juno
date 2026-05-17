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

class TransferUseCaseTest {

	private TransactionRepository transactionRepository;
	private TransactionValidator transactionValidator;
	private TransferUseCase useCase;

	@BeforeEach
	void setUp() {
		transactionRepository = mock(TransactionRepository.class);
		transactionValidator  = mock(TransactionValidator.class);
		useCase = new TransferUseCase(transactionRepository, transactionValidator);
		when(transactionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
	}

	@Test
	void savesTransactionWhenIdempotencyKeyIsNew() {
		useCase.transfer(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("100.00"), "PHP", UUID.randomUUID().toString());

		verify(transactionRepository, times(1)).save(any());
	}

	@Test
	void throwsDuplicateExceptionWhenIdempotencyKeyExists() {
		String key = "duplicate-key";
		doThrow(new DuplicateIdempotencyKeyException(buildTransaction()))
			   .when(transactionValidator).validateIdempotencyKey(key);

		assertThatThrownBy(() ->
			   useCase.transfer(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("100.00"), "PHP", key)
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
			   useCase.transfer(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("100.00"), "PHP", key)
		).isInstanceOf(DuplicateIdempotencyKeyException.class)
			   .extracting(ex -> ((DuplicateIdempotencyKeyException) ex).getOriginalTransaction())
			   .isEqualTo(existing);
	}

	@Test
	void savedTransactionHasCorrectType() {
		ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);

		useCase.transfer(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("100.00"), "PHP", UUID.randomUUID().toString());

		verify(transactionRepository).save(captor.capture());
		assertThat(captor.getValue().getType()).isEqualTo(TransactionType.TRANSFER);
	}

	@Test
	void savedTransactionHasPendingStatus() {
		ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);

		useCase.transfer(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("100.00"), "PHP", UUID.randomUUID().toString());

		verify(transactionRepository).save(captor.capture());
		assertThat(captor.getValue().getStatus()).isEqualTo(TransactionStatus.PENDING);
	}

	@Test
	void savedTransactionPreservesSourceAndTargetWallets() {
		ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
		UUID sourceWalletId = UUID.randomUUID();
		UUID targetWalletId = UUID.randomUUID();

		useCase.transfer(sourceWalletId, targetWalletId, new BigDecimal("100.00"), "PHP", UUID.randomUUID().toString());

		verify(transactionRepository).save(captor.capture());
		assertThat(captor.getValue().getWalletId()).isEqualTo(sourceWalletId);
		assertThat(captor.getValue().getTargetWalletId()).isEqualTo(targetWalletId);
	}

	@Test
	void savedTransactionPreservesAmount() {
		ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
		BigDecimal amount = new BigDecimal("999.00");

		useCase.transfer(UUID.randomUUID(), UUID.randomUUID(), amount, "PHP", UUID.randomUUID().toString());

		verify(transactionRepository).save(captor.capture());
		assertThat(captor.getValue().getAmount()).isEqualByComparingTo(amount);
	}

	@Test
	void validatorIsCalledWithIdempotencyKey() {
		String key = UUID.randomUUID().toString();

		useCase.transfer(UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("100.00"), "PHP", key);

		verify(transactionValidator, times(1)).validateIdempotencyKey(key);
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