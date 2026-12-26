/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.model;

import java.math.BigDecimal;
import org.juno.core.domain.enums.fee.FeeType;

/**
 * How a fee is charged for a kind of transaction: a flat amount, a percentage, or both, optionally
 * clamped between a floor and a cap.
 *
 * @param type how the fee is calculated
 * @param flatAmount fixed part of the fee, zero if unset
 * @param percentage rate in percent (2.5 means 2.5%), zero if unset
 * @param feeFloor minimum fee, or {@code null} for none
 * @param feeCap maximum fee, or {@code null} for none
 */
public record FeeRule(
    FeeType type,
    BigDecimal flatAmount,
    BigDecimal percentage,
    BigDecimal feeFloor,
    BigDecimal feeCap) {

  public FeeRule {
    if (flatAmount == null) flatAmount = BigDecimal.ZERO;
    if (percentage == null) percentage = BigDecimal.ZERO;
  }
}
