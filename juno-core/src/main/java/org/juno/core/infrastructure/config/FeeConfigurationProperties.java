/*
 * Juno Core - Payment & Wallet Engine
 * Copyright (C) 2026 Jake Viado
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.juno.core.infrastructure.config;

import jakarta.validation.constraints.NotNull;
import org.juno.core.domain.enums.fee.FeeType;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Externalized configuration properties for payment transaction fee rules.
 * <p>
 * Binds external configuration properties prefixed with {@code fee-config} to a structured
 * key-value mapping of gateway providers, transaction types, and fee rules.
 * </p>
 *
 * @param gateways      map of normalized gateway identifiers to transaction type fee rule mappings; must not be {@code null}
 * @param defaultRule   fallback fee rule applied when no specific gateway or transaction type match is found
 */
@Validated
@ConfigurationProperties(prefix = "fee-config")
public record FeeConfigurationProperties(
        @NotNull Map<String, Map<TransactionType, FeeRule>> gateways,
        FeeRule defaultRule
)
{
    /**
     * Configuration definition for a specific fee rule.
     *
     * @param type          the calculation strategy (FLAT, PERCENTAGE, COMBINED)
     * @param flatAmount    the fixed monetary fee amount; defaults to {@link BigDecimal#ZERO} if unconfigured
     * @param percentage    the rate percentage fee; defaults to {@link BigDecimal#ZERO} if unconfigured
     */
    public record FeeRule(
            FeeType type,
            BigDecimal flatAmount,
            BigDecimal percentage,
            BigDecimal feeFloor,
            BigDecimal feeCap
    )
    {
        /** Compact constructor providing default zero values for unconfigured fee amounts. */
        public FeeRule
        {
            if (flatAmount == null) flatAmount = BigDecimal.ZERO;
            if (percentage == null) percentage = BigDecimal.ZERO;
        }
    }
}
