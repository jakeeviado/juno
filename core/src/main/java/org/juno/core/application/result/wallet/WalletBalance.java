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
package org.juno.core.application.result.wallet;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Result container representing a computed wallet balance derived from ledger entries.
 *
 * @param walletId unique wallet identifier.
 * @param balance the dynamically computed balance amount.
 * @param currency ISO currency code.
 * @param computedAt timestamp when the balance was calculated.
 */
public record WalletBalance(
    UUID walletId, BigDecimal balance, String currency, Instant computedAt) {}
