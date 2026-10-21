/*
 * Juno Core: Digital Wallet and Payment Microservice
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

import java.math.BigDecimal;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.enums.transaction.TransactionType;

/**
 * Command to evaluate and calculate transaction fees.
 *
 * @param gateway target {@link PaymentGatewayProvider} handling the transaction.
 * @param paymentMethod specific payment source token or channel.
 * @param transactionType classification of the transaction.
 * @param amount principal transaction amount.
 * @param currency ISO 4217 currency code.
 */
public record FeeCalculationContext(
    PaymentGatewayProvider gateway,
    String paymentMethod,
    TransactionType transactionType,
    BigDecimal amount,
    String currency) {}
