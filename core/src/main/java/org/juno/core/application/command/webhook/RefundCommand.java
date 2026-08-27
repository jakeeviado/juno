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
 * Command representing a payment refund notification to be processed by settlement logic.
 *
 * @param floatWalletId    the unique identifier of the payment gateway's float/clearing wallet
 * @param gatewayReference the provider-specific payment intent or charge reference identifier
 * @param refundedAmount   the cumulative amount refunded for the transaction
 * @param totalAmount      the total original amount of the transaction
 */
public record RefundCommand(
        UUID floatWalletId,
        String gatewayReference,
        Long refundedAmount,
        Long totalAmount
) {}