/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.command.webhook;

import java.util.UUID;

/**
 * Command representing a payment refund notification to be processed by settlement logic.
 *
 * @param floatWalletId unique identifier of the payment gateway's float/clearing wallet.
 * @param gatewayReference provider-specific payment intent or charge reference identifier.
 * @param refundedAmount cumulative amount refunded for the transaction (in minor units/cents).
 * @param totalAmount total original amount of the transaction (in minor units/cents).
 */
public record RefundCommand(
    UUID floatWalletId, String gatewayReference, Long refundedAmount, Long totalAmount) {}
