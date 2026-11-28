/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.domain.validator.transaction;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.exception.wallet.WalletCurrencyMismatchException;
import org.juno.core.domain.exception.wallet.WalletNotFoundException;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.domain.port.repository.wallet.WalletRepository;

class TransactionValidatorTest {

  private final WalletRepository walletRepository = mock(WalletRepository.class);
  private final TransactionValidator validator =
      new TransactionValidator(mock(TransactionRepository.class), walletRepository);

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
}
