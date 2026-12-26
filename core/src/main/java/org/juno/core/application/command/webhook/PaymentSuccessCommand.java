/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.command.webhook;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Command carrying successful payment details parsed from a payment gateway webhook.
 *
 * @param gatewayReference unique gateway identifier for the successful transaction.
 * @param sourceFloatWalletId float/clearing wallet ID of the payment gateway.
 * @param feeWalletId platform fee wallet designated to collect processing fees.
 */
public record PaymentSuccessCommand(
    @NotBlank(message = "Gateway reference must not be blank") String gatewayReference,
    @NotNull(message = "Source float wallet ID must not be null") UUID sourceFloatWalletId,
    UUID feeWalletId) {}
