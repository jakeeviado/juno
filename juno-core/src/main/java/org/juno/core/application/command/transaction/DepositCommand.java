/*
 * Juno Core - Payment & Wallet Engine
 * Copyright (C) 2026 Jake Viado (oomkilled)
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
 * Command object carrying the input required to initiate a deposit.
 *
 * @param walletId        the UUID of the destination wallet; must not be {@code null}
 * @param amount          the amount to deposit; must be positive
 * @param currency        the ISO 4217 currency code (e.g. {@code "PHP"}, {@code "USD"})
 * @param idempotencyKey  a client-generated unique key to ensure exactly-once processing;
 *                        must not be blank
 * @param source          the PayMongo payment method source token (e.g. {@code "GCASH"},
 *                        {@code "card"}); provided by the client after tokenization
 * */
public record DepositCommand(
        UUID       walletId,
        BigDecimal amount,
        String     currency,
	    String     idempotencyKey,
		String     source
) {}
