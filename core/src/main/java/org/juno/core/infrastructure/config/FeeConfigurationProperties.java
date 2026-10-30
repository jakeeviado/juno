/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.infrastructure.config;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Map;
import org.juno.core.domain.enums.fee.FeeType;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Externalized configuration properties for payment transaction fee rules.
 *
 * <p>Binds external configuration properties prefixed with {@code fee-config} to a structured
 * key-value mapping of gateway providers, transaction types, and fee rules.
 *
 * @param gateways map of normalized gateway identifiers to transaction type fee rule mappings; must
 *     not be {@code null}
 * @param defaultRule fallback fee rule applied when no specific gateway or transaction type match
 *     is found
 */
@Validated
@ConfigurationProperties(prefix = "fee-config")
public record FeeConfigurationProperties(
    @NotNull Map<String, Map<TransactionType, FeeRule>> gateways, FeeRule defaultRule) {
  /**
   * Configuration definition for a specific fee rule.
   *
   * @param type the calculation strategy (FLAT, PERCENTAGE, COMBINED)
   * @param flatAmount the fixed monetary fee amount; defaults to {@link BigDecimal#ZERO} if
   *     unconfigured
   * @param percentage the rate percentage fee; defaults to {@link BigDecimal#ZERO} if unconfigured
   */
  public record FeeRule(
      FeeType type,
      BigDecimal flatAmount,
      BigDecimal percentage,
      BigDecimal feeFloor,
      BigDecimal feeCap) {
    /** Compact constructor providing default zero values for unconfigured fee amounts. */
    public FeeRule {
      if (flatAmount == null) flatAmount = BigDecimal.ZERO;
      if (percentage == null) percentage = BigDecimal.ZERO;
    }
  }
}
