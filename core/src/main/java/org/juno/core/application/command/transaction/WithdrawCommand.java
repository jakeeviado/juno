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
package org.juno.core.application.command.transaction;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Command containing the required parameters to initiate a wallet withdrawal operation.
 * <p>
 * Passed to {@link org.juno.core.application.port.in.transaction.WithdrawUseCase} to register
 * an external fund payout request from a specified wallet.
 * </p>
 *
 * @param walletId       the unique identifier of the source wallet requesting the withdrawal
 * @param amount         the monetary amount to be debited/withdrawn
 * @param currency       the ISO 4217 currency code of the withdrawal amount
 * @param idempotencyKey a unique client-generated key used to prevent duplicate withdrawal requests
 */
public record WithdrawCommand(
        UUID walletId,
        BigDecimal amount,
        String currency,
        String idempotencyKey,
        String source
) {}
