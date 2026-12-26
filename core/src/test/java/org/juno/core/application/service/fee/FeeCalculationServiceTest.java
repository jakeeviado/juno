/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.fee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.juno.core.application.command.fee.FeeCalculationContext;
import org.juno.core.application.port.out.fee.FeeRuleProvider;
import org.juno.core.domain.enums.fee.FeeType;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.model.FeeRule;

class FeeCalculationServiceTest {

  private final FeeRuleProvider ruleProvider = mock(FeeRuleProvider.class);
  private final FeeCalculationService service = new FeeCalculationService(ruleProvider);

  private void ruleIs(FeeRule rule) {
    when(ruleProvider.findRule(any(), any(), any())).thenReturn(Optional.ofNullable(rule));
  }

  private BigDecimal feeFor(String amount) {
    return service.calculateFee(
        new FeeCalculationContext(
            PaymentGatewayProvider.PAYMONGO,
            "gcash",
            TransactionType.DEPOSIT,
            new BigDecimal(amount),
            "PHP"));
  }

  private static FeeRule rule(FeeType type, String flat, String pct, String floor, String cap) {
    return new FeeRule(
        type,
        flat == null ? null : new BigDecimal(flat),
        pct == null ? null : new BigDecimal(pct),
        floor == null ? null : new BigDecimal(floor),
        cap == null ? null : new BigDecimal(cap));
  }

  @Test
  void flatFeeIgnoresTheAmount() {
    ruleIs(rule(FeeType.FLAT, "5.00", null, null, null));

    assertThat(feeFor("100.00")).isEqualByComparingTo("5.00");
    assertThat(feeFor("9999.00")).isEqualByComparingTo("5.00");
  }

  @Test
  void percentageFeeRoundsHalfUpToTwoDecimals() {
    ruleIs(rule(FeeType.PERCENTAGE, null, "2.5", null, null));

    assertThat(feeFor("1000.00")).isEqualByComparingTo("25.00");
    // 100.33 * 2.5% = 2.50825 -> 2.51
    assertThat(feeFor("100.33")).isEqualByComparingTo("2.51");
  }

  @Test
  void combinedFeeAddsFlatAndPercentage() {
    ruleIs(rule(FeeType.COMBINED, "3.00", "2", null, null));

    assertThat(feeFor("500.00")).isEqualByComparingTo("13.00");
  }

  @Test
  void feeIsRaisedToTheFloor() {
    ruleIs(rule(FeeType.PERCENTAGE, null, "1", "5.00", null));

    assertThat(feeFor("100.00")).isEqualByComparingTo("5.00");
  }

  @Test
  void feeIsLimitedToTheCap() {
    ruleIs(rule(FeeType.PERCENTAGE, null, "10", null, "50.00"));

    assertThat(feeFor("1000.00")).isEqualByComparingTo("50.00");
  }

  @Test
  void noRuleMeansNoFee() {
    ruleIs(null);

    assertThat(feeFor("100.00")).isEqualByComparingTo("0");
  }

  @Test
  void nonPositiveOrMissingAmountsCostNothingAndSkipTheLookup() {
    assertThat(feeFor("0")).isEqualByComparingTo("0");
    assertThat(feeFor("-10.00")).isEqualByComparingTo("0");
    assertThat(service.calculateFee(null)).isEqualByComparingTo("0");
    assertThat(
            service.calculateFee(
                new FeeCalculationContext(null, "x", TransactionType.TRANSFER, null, "PHP")))
        .isEqualByComparingTo("0");

    verifyNoInteractions(ruleProvider);
  }

  @Test
  void asksTheProviderForTheRuleOfThisTransaction() {
    ruleIs(rule(FeeType.FLAT, "1.00", null, null, null));

    service.calculateFee(
        new FeeCalculationContext(
            PaymentGatewayProvider.STRIPE,
            "card",
            TransactionType.WITHDRAWAL,
            new BigDecimal("10.00"),
            "PHP"));

    verify(ruleProvider)
        .findRule(PaymentGatewayProvider.STRIPE, "card", TransactionType.WITHDRAWAL);
  }
}
