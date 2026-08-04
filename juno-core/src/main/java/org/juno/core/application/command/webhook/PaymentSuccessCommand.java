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

import java.util.UUID;

/**
 * Command carrying successful payment details parsed from a payment gateway webhook.
 *
 * @param sourceFloatWalletId the float/clearing wallet ID of the payment gateway
 * @param gatewayReference    the unique gateway identifier (e.g., Payment Intent ID) for the successful transaction
 */
public record PaymentSuccessCommand(
        UUID sourceFloatWalletId,
        String gatewayReference
) {}