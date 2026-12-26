/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.gateway.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyUtils {

  private MoneyUtils() {}

  /**
   * Converts a major currency unit amount (e.g. {@code 100.00} PHP) to its smallest unit (e.g.
   * centavos/cents).
   *
   * @param amount amount in major currency units
   * @return amount in the smallest currency unit, rounded half-up
   */
  public static long toSmallestUnit(BigDecimal amount) {
    return amount
        .multiply(BigDecimal.valueOf(100))
        .setScale(0, RoundingMode.HALF_UP)
        .longValueExact();
  }
}
