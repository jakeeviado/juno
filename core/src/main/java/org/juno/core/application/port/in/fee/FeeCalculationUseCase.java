/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.port.in.fee;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.juno.core.application.command.fee.FeeCalculationContext;

/**
 * Input port interface for transaction fee calculation.
 *
 * <p>Serves as the primary entry point boundary for evaluating fee rules based on external payment
 * gateway configurations, transaction types, and monetary amounts.
 */
public interface FeeCalculationUseCase {

  /**
   * Calculates the transaction fee for a given gateway and transaction type. Evaluates specific
   * gateway rules, falls back to defaults if necessary, and returns {@link BigDecimal#ZERO} if no
   * matching rule is found.
   *
   * @param context fee calculation context containing gateway, transaction type, and amount.
   * @return the calculated fee amount rounded to 2 decimal places using {@link
   *     RoundingMode#HALF_UP}.
   */
  BigDecimal calculateFee(FeeCalculationContext context);
}
