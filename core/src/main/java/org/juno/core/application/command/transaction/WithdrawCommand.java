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
package org.juno.core.application.command.transaction;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Command to initiate a wallet withdrawal operation.
 *
 * @param walletId source wallet ID to debit.
 * @param amount withdrawal amount.
 * @param currency ISO 4217 currency code.
 * @param idempotencyKey unique key for idempotent execution.
 * @param source payout method token or external destination account.
 */
public record WithdrawCommand(
    UUID walletId, BigDecimal amount, String currency, String idempotencyKey, String source) {}
