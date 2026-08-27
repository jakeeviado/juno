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
package org.juno.core.application.service.fee;

import org.juno.core.application.command.fee.FeeCalculationContext;
import org.juno.core.application.port.in.fee.FeeCalculationUseCase;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.infrastructure.config.FeeConfigurationProperties;
import org.juno.core.infrastructure.config.FeeConfigurationProperties.FeeRule;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * Application service responsible for calculating transaction fees using externalized fee configurations.
 */
@Service
public class FeeCalculationService implements FeeCalculationUseCase {

    private final FeeConfigurationProperties feeConfigurationProperties;

    /**
     * Constructs the service with the externalized fee configuration properties.
     *
     * @param feeConfigurationProperties the configuration binder holding gateway fee rules and defaults
     */
    public FeeCalculationService(FeeConfigurationProperties feeConfigurationProperties)
    {
        this.feeConfigurationProperties = feeConfigurationProperties;
    }

    @Override
    public BigDecimal calculateFee(FeeCalculationContext context) {
        if (context == null || context.amount() == null || context.amount().compareTo(BigDecimal.ZERO) <= 0)
        {
            return BigDecimal.ZERO;
        }

        PaymentGatewayProvider gatewayKey = context.gateway();
        String providerCode = gatewayKey != null ? gatewayKey.getValue() : "";
        String compositeKey = (providerCode + ":" + context.paymentMethod()).toLowerCase();

        FeeRule rule = Optional.ofNullable(feeConfigurationProperties.gateways().get(compositeKey))
                .or(() -> Optional.ofNullable(feeConfigurationProperties.gateways().get(providerCode)))
                .map(typeMap -> typeMap.get(context.transactionType()))
                .orElse(feeConfigurationProperties.defaultRule());

        if(rule == null)
        {
            return BigDecimal.ZERO;
        }

        // Calculates initial fee strategy
        BigDecimal totalFee = switch (rule.type())
        {
            case FLAT -> rule.flatAmount();
            case PERCENTAGE -> calculatePercentage(context.amount(), rule.percentage());
            case COMBINED -> rule.flatAmount().add(calculatePercentage(context.amount(), rule.percentage()));
        };

        // Enforces a feeFloor (minimum fee)
        if (rule.feeFloor() != null && totalFee.compareTo(rule.feeFloor()) < 0)
        {
            totalFee = rule.feeFloor();
        }

        // Enforces a feeCap (maximum fee)
        if (rule.feeCap() != null && totalFee.compareTo(rule.feeCap()) > 0)
        {
            totalFee = rule.feeCap();
        }

        return totalFee;
    }

    private BigDecimal calculatePercentage(BigDecimal amount, BigDecimal percentage) {
        return amount.multiply(percentage).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
