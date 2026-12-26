/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.enums.fee;

/** Defines the calculation strategy type for transaction fees */
public enum FeeType {

  /** A fixed monetary fee applied regardless of the transaction principal */
  FLAT,

  /** A rate-based fee calculated as a percentage of the transaction principal */
  PERCENTAGE,

  /** A composite fee combining both a fixed flat amount and a percentage rate */
  COMBINED
}
