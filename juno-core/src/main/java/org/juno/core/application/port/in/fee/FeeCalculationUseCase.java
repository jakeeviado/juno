package org.juno.core.application.port.in.fee;

import org.juno.core.domain.enums.transaction.TransactionType;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Input port interface for transaction fee calculation.
 * <p>
 * Serves as the primary entry point boundary for evaluating fee rules based on
 * external payment gateway configurations, transaction types, and monetary amounts.
 * </p>
 */
public interface FeeCalculationUseCase {

    /**
     * Calculates the transaction fee for a given gateway and transaction type.
     * <p>
     * Looks up the specific rule matching the gateway name (case-insensitive) and transaction type.
     * If no specific rule is found, falls back to the default rule. If no rule or default exists,
     * returns {@link BigDecimal#ZERO}.
     * </p>
     *
     * @param gateway         the payment gateway provider identifier (e.g., {@code "STRIPE"}, {@code "PAYMONGO"})
     * @param transactionType the type of transaction being processed (e.g., {@code DEPOSIT}, {@code WITHDRAWAL})
     * @param amount          the principal monetary amount of the transaction
     * @return the calculated fee amount rounded to 2 decimal places using {@link RoundingMode#HALF_UP}
     */
    BigDecimal calculateFee(String gateway, TransactionType transactionType, BigDecimal amount);
}
