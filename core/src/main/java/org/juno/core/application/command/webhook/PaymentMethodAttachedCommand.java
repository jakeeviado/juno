/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.core.application.command.webhook;

/**
 * Command carrying payment method attachment details parsed from a payment gateway webhook.
 *
 * @param paymentMethodId the unique identifier of the payment method.
 * @param customerId unique identifier of the gateway customer profile.
 * @param cardBrand card brand (e.g., visa, mastercard).
 * @param cardLast4 last four digits of the card.
 */
public record PaymentMethodAttachedCommand(
    String paymentMethodId, String customerId, String cardBrand, String cardLast4) {}
