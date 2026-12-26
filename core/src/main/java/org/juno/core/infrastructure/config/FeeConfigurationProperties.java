/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.config;

import jakarta.validation.constraints.NotNull;
import java.util.Map;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.model.FeeRule;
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
    @NotNull Map<String, Map<TransactionType, FeeRule>> gateways, FeeRule defaultRule) {}
