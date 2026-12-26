/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.juno.core.domain.enums.fee.FeeType;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.model.FeeRule;

class ConfiguredFeeRuleProviderTest {

  private static FeeRule flat(String amount) {
    return new FeeRule(FeeType.FLAT, new BigDecimal(amount), null, null, null);
  }

  private static final FeeRule GCASH_DEPOSIT = flat("1.00");
  private static final FeeRule PAYMONGO_DEPOSIT = flat("2.00");
  private static final FeeRule DEFAULT = flat("9.00");

  private ConfiguredFeeRuleProvider providerWith(FeeRule defaultRule) {
    return new ConfiguredFeeRuleProvider(
        new FeeConfigurationProperties(
            Map.of(
                "paymongo:gcash", Map.of(TransactionType.DEPOSIT, GCASH_DEPOSIT),
                "paymongo", Map.of(TransactionType.DEPOSIT, PAYMONGO_DEPOSIT)),
            defaultRule));
  }

  @Test
  void gatewayAndMethodEntryWins() {
    assertThat(
            providerWith(DEFAULT)
                .findRule(PaymentGatewayProvider.PAYMONGO, "GCash", TransactionType.DEPOSIT))
        .contains(GCASH_DEPOSIT);
  }

  @Test
  void fallsBackToTheGatewayEntry() {
    assertThat(
            providerWith(DEFAULT)
                .findRule(PaymentGatewayProvider.PAYMONGO, "maya", TransactionType.DEPOSIT))
        .contains(PAYMONGO_DEPOSIT);
  }

  @Test
  void fallsBackToTheDefaultRule() {
    assertThat(
            providerWith(DEFAULT)
                .findRule(PaymentGatewayProvider.STRIPE, "card", TransactionType.DEPOSIT))
        .contains(DEFAULT);
  }

  @Test
  void internalTransactionsWithoutAGatewayUseTheDefaultRule() {
    assertThat(providerWith(DEFAULT).findRule(null, "INTERNAL", TransactionType.TRANSFER))
        .contains(DEFAULT);
  }

  @Test
  void isEmptyWhenNothingMatchesAndThereIsNoDefault() {
    assertThat(
            providerWith(null)
                .findRule(PaymentGatewayProvider.STRIPE, "card", TransactionType.DEPOSIT))
        .isEmpty();
  }
}
