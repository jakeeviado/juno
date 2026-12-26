/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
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
