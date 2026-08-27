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
package org.juno.core.application.command.webhook;

/**
 * Command carrying payment method attachment details parsed from a payment gateway webhook.
 *
 * @param paymentMethodId the unique identifier of the payment method
 * @param customerId the unique identifier of the gateway customer profile
 * @param cardBrand the card brand (e.g., visa, mastercard)
 * @param cardLast4 the last four digits of the card
 */
public record PaymentMethodAttachedCommand(
        String paymentMethodId,
        String customerId,
        String cardBrand,
        String cardLast4
) {}