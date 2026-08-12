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
package org.juno.core.application.port.in.fee;

import org.juno.core.application.command.fee.FeeCalculationContext;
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
     * @return the calculated fee amount rounded to 2 decimal places using {@link RoundingMode#HALF_UP}
     */
    BigDecimal calculateFee(FeeCalculationContext context);
}
