/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.config;

import java.util.Optional;
import org.juno.core.application.port.out.fee.FeeRuleProvider;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.model.FeeRule;
import org.springframework.stereotype.Component;

/**
 * Looks up fee rules from the {@code fee-config} application properties.
 *
 * <p>Resolution order: {@code gateway:method} entry, then {@code gateway} entry, then the default
 * rule. An entry that exists but has no rule for the transaction type falls through to the default.
 */
@Component
public class ConfiguredFeeRuleProvider implements FeeRuleProvider {

  private final FeeConfigurationProperties properties;

  public ConfiguredFeeRuleProvider(FeeConfigurationProperties properties) {
    this.properties = properties;
  }

  @Override
  public Optional<FeeRule> findRule(
      PaymentGatewayProvider gateway, String paymentMethod, TransactionType transactionType) {
    String providerCode = gateway != null ? gateway.getValue() : "";
    String compositeKey = (providerCode + ":" + paymentMethod).toLowerCase();

    FeeRule rule =
        Optional.ofNullable(properties.gateways().get(compositeKey))
            .or(() -> Optional.ofNullable(properties.gateways().get(providerCode)))
            .map(typeMap -> typeMap.get(transactionType))
            .orElse(properties.defaultRule());

    return Optional.ofNullable(rule);
  }
}
