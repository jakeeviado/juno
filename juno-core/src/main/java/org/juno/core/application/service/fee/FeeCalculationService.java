package org.juno.core.application.service.fee;

import org.juno.core.application.port.in.fee.FeeCalculationUseCase;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.infrastructure.config.FeeConfigurationProperties;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * Application service responsible for calculating transaction fees based on external gateway configurations and transaction types.
 */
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
    public BigDecimal calculateFee(String gateway, TransactionType transactionType, BigDecimal amount)
    {
        // can return empty
        FeeConfigurationProperties.FeeRule rule = Optional.ofNullable(feeConfigurationProperties.gateways().get(gateway.toLowerCase()))
                .map(typeMap -> typeMap.get(transactionType))
                .orElse(feeConfigurationProperties.defaultRule());

        if(rule == null)
        {
            return BigDecimal.ZERO;
        }

        BigDecimal totalFee = BigDecimal.ZERO;

        switch (rule.type())
        {
            case FLAT -> totalFee = rule.flatAmount();
            case PERCENTAGE -> totalFee = calculatePercentage(amount, rule.percentage());
            case COMBINED -> totalFee = rule.flatAmount().add(calculatePercentage(amount, rule.percentage()));
        }

        return totalFee;
    }

    private BigDecimal calculatePercentage(BigDecimal amount, BigDecimal percentage)
    {
        return amount.multiply(percentage).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
