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
 * Command to initiate a transfer between two wallets.
 *
 * @param sourceWalletId debit wallet ID.
 * @param targetWalletId credit wallet ID.
 * @param amount transfer amount.
 * @param currency the ISO 4217 currency code.
 * @param idempotencyKey unique key for idempotent execution.
 */
public record TransferCommand(
    UUID sourceWalletId,
    UUID targetWalletId,
    BigDecimal amount,
    String currency,
    String idempotencyKey) {}
