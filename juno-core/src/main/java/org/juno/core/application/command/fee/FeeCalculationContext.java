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
package org.juno.core.application.command.fee;

import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.enums.transaction.TransactionType;
import java.math.BigDecimal;

/**
 * Context payload containing attributes required to evaluate and calculate transaction fees.
 * <p>
 * Passed to application services to resolve fee rules based on the active payment gateway,
 * payment method, transaction classification, and financial parameters.
 * </p>
 *
 * @param gateway the target {@link PaymentGatewayProvider} handling the transaction
 * @param paymentMethod the specific payment source token or channel (e.g. {@code "gcash"}, {@code "card"})
 * @param transactionType the classification of the transaction (e.g. {@link TransactionType#DEPOSIT})
 * @param amount the principal transaction amount
 * @param currency the ISO 4217 3-letter currency code (e.g. {@code "PHP"}, {@code "USD"})
 */
public record FeeCalculationContext(
        PaymentGatewayProvider gateway,
        String paymentMethod,
        TransactionType transactionType,
        BigDecimal amount,
        String currency
) {}