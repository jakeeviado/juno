package org.watchdogs.juno.application.usecase.transaction;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.watchdogs.juno.application.command.transaction.DepositCommand;
import org.watchdogs.juno.domain.entity.transaction.Transaction;
import org.watchdogs.juno.domain.enums.transaction.TransactionStatus;
import org.watchdogs.juno.domain.enums.transaction.TransactionType;
import org.watchdogs.juno.domain.exception.transaction.DuplicateIdempotencyKeyException;
import org.watchdogs.juno.domain.port.gateway.PaymentGatewayClient;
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
	private PaymentGatewayClient paymentGatewayClient;
	private DepositUseCase useCase;

	@BeforeEach
	void setUp() {
		transactionRepository  = mock(TransactionRepository.class);
		transactionValidator   = mock(TransactionValidator.class);
		paymentGatewayClient   = mock(PaymentGatewayClient.class);
		useCase = new DepositUseCase(transactionRepository, paymentGatewayClient, transactionValidator);

		when(transactionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
		when(paymentGatewayClient.createPaymentIntent(any(), any(), any())).thenReturn("pm-ref-123");
	}

	private DepositCommand buildCommand() {
		return new DepositCommand(UUID.randomUUID(), new BigDecimal("500.00"), "PHP", UUID.randomUUID().toString(), "GCASH");
	}

	@Test
	void savesTransactionWhenIdempotencyKeyIsNew() {
		useCase.deposit(buildCommand());
		verify(transactionRepository, times(1)).save(any());
	}

	@Test
	void throwsDuplicateExceptionWhenIdempotencyKeyExists() {
		String key = "duplicate-key";
		doThrow(new DuplicateIdempotencyKeyException(buildTransaction()))
				.when(transactionValidator).validateIdempotencyKey(key);

		assertThatThrownBy(() ->
				useCase.deposit(new DepositCommand(UUID.randomUUID(), new BigDecimal("500.00"), "PHP", key, "GCASH"))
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
				useCase.deposit(new DepositCommand(UUID.randomUUID(), new BigDecimal("500.00"), "PHP", key, "GCASH"))
		).isInstanceOf(DuplicateIdempotencyKeyException.class)
				.extracting(ex -> ((DuplicateIdempotencyKeyException) ex).getOriginalTransaction())
				.isEqualTo(existing);
	}

	@Test
	void savedTransactionHasCorrectType() {
		ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
		useCase.deposit(buildCommand());
		verify(transactionRepository).save(captor.capture());
		assertThat(captor.getValue().getType()).isEqualTo(TransactionType.DEPOSIT);
	}

	@Test
	void savedTransactionHasInitiatedStatus() {
		ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
		useCase.deposit(buildCommand());
		verify(transactionRepository).save(captor.capture());
		assertThat(captor.getValue().getStatus()).isEqualTo(TransactionStatus.INITIATED);
	}

	@Test
	void savedTransactionPreservesAmount() {
		ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
		BigDecimal amount = new BigDecimal("750.00");
		useCase.deposit(new DepositCommand(UUID.randomUUID(), amount, "PHP", UUID.randomUUID().toString(), "GCASH"));
		verify(transactionRepository).save(captor.capture());
		assertThat(captor.getValue().getAmount()).isEqualByComparingTo(amount);
	}

	@Test
	void savedTransactionHasGatewayReference() {
		ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
		useCase.deposit(buildCommand());
		verify(transactionRepository).save(captor.capture());
		assertThat(captor.getValue().getGatewayReference()).isEqualTo("pm-ref-123");
	}

	@Test
	void validatorIsCalledWithIdempotencyKey() {
		String key = UUID.randomUUID().toString();
		useCase.deposit(new DepositCommand(UUID.randomUUID(), new BigDecimal("500.00"), "PHP", key, "GCASH"));
		verify(transactionValidator, times(1)).validateIdempotencyKey(key);
	}

	@Test
	void paymentGatewayIsCalledWithCorrectArguments() {
		BigDecimal amount = new BigDecimal("500.00");
		useCase.deposit(new DepositCommand(UUID.randomUUID(), amount, "PHP", UUID.randomUUID().toString(), "GCASH"));
		verify(paymentGatewayClient, times(1)).createPaymentIntent(amount, "PHP", "GCASH");
	}

	private Transaction buildTransaction() {
		return Transaction.builder()
				.idempotencyKey("duplicate-key")
				.walletId(UUID.randomUUID())
				.type(TransactionType.DEPOSIT)
				.status(TransactionStatus.INITIATED)
				.amount(new BigDecimal("500.00"))
				.currency("PHP")
				.build();
	}
}