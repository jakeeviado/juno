/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.fee;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.juno.core.application.command.fee.FeeCalculationContext;
import org.juno.core.application.port.in.fee.FeeCalculationUseCase;
import org.juno.core.application.port.out.fee.FeeRuleProvider;
import org.juno.core.domain.model.FeeRule;
import org.springframework.stereotype.Service;

/**
 * Application service responsible for calculating transaction fees using externalized fee
 * configurations.
 */
@Service
public class FeeCalculationService implements FeeCalculationUseCase {

  private final FeeRuleProvider feeRuleProvider;

  public FeeCalculationService(FeeRuleProvider feeRuleProvider) {
    this.feeRuleProvider = feeRuleProvider;
  }

  @Override
  public BigDecimal calculateFee(FeeCalculationContext context) {
    if (context == null
        || context.amount() == null
        || context.amount().compareTo(BigDecimal.ZERO) <= 0) {
      return BigDecimal.ZERO;
    }

    FeeRule rule =
        feeRuleProvider
            .findRule(context.gateway(), context.paymentMethod(), context.transactionType())
            .orElse(null);

    if (rule == null) {
      return BigDecimal.ZERO;
    }

    // Calculates initial fee strategy
    BigDecimal totalFee =
        switch (rule.type()) {
          case FLAT -> rule.flatAmount();
          case PERCENTAGE -> calculatePercentage(context.amount(), rule.percentage());
          case COMBINED ->
              rule.flatAmount().add(calculatePercentage(context.amount(), rule.percentage()));
        };

    // Enforces a feeFloor (minimum fee)
    if (rule.feeFloor() != null && totalFee.compareTo(rule.feeFloor()) < 0) {
      totalFee = rule.feeFloor();
    }

    // Enforces a feeCap (maximum fee)
    if (rule.feeCap() != null && totalFee.compareTo(rule.feeCap()) > 0) {
      totalFee = rule.feeCap();
    }

    return totalFee;
  }

  private BigDecimal calculatePercentage(BigDecimal amount, BigDecimal percentage) {
    return amount.multiply(percentage).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
  }
}
