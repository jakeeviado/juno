/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.application.service.fee;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import org.juno.core.application.command.fee.FeeCalculationContext;
import org.juno.core.application.port.in.fee.FeeCalculationUseCase;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.infrastructure.config.FeeConfigurationProperties;
import org.juno.core.infrastructure.config.FeeConfigurationProperties.FeeRule;
import org.springframework.stereotype.Service;

/**
 * Application service responsible for calculating transaction fees using externalized fee
 * configurations.
 */
@Service
public class FeeCalculationService implements FeeCalculationUseCase {

  private final FeeConfigurationProperties feeConfigurationProperties;

  public FeeCalculationService(FeeConfigurationProperties feeConfigurationProperties) {
    this.feeConfigurationProperties = feeConfigurationProperties;
  }

  @Override
  public BigDecimal calculateFee(FeeCalculationContext context) {
    if (context == null
        || context.amount() == null
        || context.amount().compareTo(BigDecimal.ZERO) <= 0) {
      return BigDecimal.ZERO;
    }

    PaymentGatewayProvider gatewayKey = context.gateway();
    String providerCode = gatewayKey != null ? gatewayKey.getValue() : "";
    String compositeKey = (providerCode + ":" + context.paymentMethod()).toLowerCase();

    FeeRule rule =
        Optional.ofNullable(feeConfigurationProperties.gateways().get(compositeKey))
            .or(() -> Optional.ofNullable(feeConfigurationProperties.gateways().get(providerCode)))
            .map(typeMap -> typeMap.get(context.transactionType()))
            .orElse(feeConfigurationProperties.defaultRule());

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
