/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.validator.transaction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.exception.transaction.IdempotencyConflictException;
import org.juno.core.domain.exception.wallet.WalletCurrencyMismatchException;
import org.juno.core.domain.exception.wallet.WalletNotFoundException;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.domain.port.repository.wallet.WalletRepository;

class TransactionValidatorTest {

  private final WalletRepository walletRepository = mock(WalletRepository.class);
  private final TransactionRepository transactionRepository = mock(TransactionRepository.class);
  private final TransactionValidator validator =
      new TransactionValidator(transactionRepository, walletRepository);

  private UUID walletIn(Currency currency) {
    UUID id = UUID.randomUUID();
    Wallet wallet = new Wallet();
    wallet.setId(id);
    wallet.setCurrency(currency);
    when(walletRepository.findById(id)).thenReturn(Optional.of(wallet));
    return id;
  }

  @Test
  void acceptsRequestCurrencyThatMatchesTheWallet() {
    UUID id = walletIn(Currency.PHP);

    assertThatCode(() -> validator.validateRequestCurrency(id, "PHP")).doesNotThrowAnyException();
    assertThatCode(() -> validator.validateRequestCurrency(id, "php")).doesNotThrowAnyException();
  }

  @Test
  void rejectsRequestCurrencyThatDiffersFromTheWallet() {
    UUID id = walletIn(Currency.PHP);

    assertThatThrownBy(() -> validator.validateRequestCurrency(id, "USD"))
        .isInstanceOf(WalletCurrencyMismatchException.class);
  }

  @Test
  void rejectsMissingRequestCurrency() {
    UUID id = walletIn(Currency.PHP);

    assertThatThrownBy(() -> validator.validateRequestCurrency(id, null))
        .isInstanceOf(WalletCurrencyMismatchException.class);
  }

  @Test
  void rejectsUnknownWallet() {
    when(walletRepository.findById(org.mockito.ArgumentMatchers.any()))
        .thenReturn(Optional.empty());

    assertThatThrownBy(() -> validator.validateRequestCurrency(UUID.randomUUID(), "PHP"))
        .isInstanceOf(WalletNotFoundException.class);
  }

  private static final UUID SOURCE = UUID.randomUUID();
  private static final UUID TARGET = UUID.randomUUID();

  private Transaction storedTransfer() {
    return Transaction.builder()
        .idempotencyKey("key-1")
        .walletId(SOURCE)
        .targetWalletId(TARGET)
        .type(TransactionType.TRANSFER)
        .amount(new BigDecimal("100.00"))
        .currency("PHP")
        .build();
  }

  private IdempotentRequest transferRequest(String amount, String currency) {
    return new IdempotentRequest(
        TransactionType.TRANSFER, SOURCE, TARGET, new BigDecimal(amount), currency);
  }

  @Test
  void newIdempotencyKeyIsNotAReplay() {
    when(transactionRepository.findByIdempotencyKey("key-1")).thenReturn(Optional.empty());

    assertThat(validator.findIdempotentReplay("key-1", transferRequest("100.00", "PHP"))).isEmpty();
  }

  @Test
  void sameRequestReturnsTheOriginalTransaction() {
    Transaction stored = storedTransfer();
    when(transactionRepository.findByIdempotencyKey("key-1")).thenReturn(Optional.of(stored));

    // amount scale and currency case must not matter: 100.0 == 100.00, php == PHP
    assertThat(validator.findIdempotentReplay("key-1", transferRequest("100.0", "php")))
        .containsSame(stored);
  }

  @Test
  void keyReusedWithADifferentAmountIsAConflict() {
    Transaction stored = storedTransfer();
    when(transactionRepository.findByIdempotencyKey("key-1")).thenReturn(Optional.of(stored));

    assertThatThrownBy(
            () -> validator.findIdempotentReplay("key-1", transferRequest("100.01", "PHP")))
        .isInstanceOf(IdempotencyConflictException.class)
        .extracting(ex -> ((IdempotencyConflictException) ex).getOriginalTransaction())
        .isSameAs(stored);
  }

  @Test
  void keyReusedWithADifferentCurrencyTargetOrTypeIsAConflict() {
    when(transactionRepository.findByIdempotencyKey("key-1"))
        .thenReturn(Optional.of(storedTransfer()));

    assertThatThrownBy(
            () -> validator.findIdempotentReplay("key-1", transferRequest("100.00", "USD")))
        .isInstanceOf(IdempotencyConflictException.class);

    assertThatThrownBy(
            () ->
                validator.findIdempotentReplay(
                    "key-1",
                    new IdempotentRequest(
                        TransactionType.TRANSFER,
                        SOURCE,
                        UUID.randomUUID(),
                        new BigDecimal("100.00"),
                        "PHP")))
        .isInstanceOf(IdempotencyConflictException.class);

    assertThatThrownBy(
            () ->
                validator.findIdempotentReplay(
                    "key-1",
                    new IdempotentRequest(
                        TransactionType.WITHDRAWAL, SOURCE, null, new BigDecimal("100.00"), "PHP")))
        .isInstanceOf(IdempotencyConflictException.class);
  }
}
