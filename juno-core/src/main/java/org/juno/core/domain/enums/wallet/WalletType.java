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
package org.juno.core.domain.enums.wallet;

/**
 * Defines the type of {@link org.juno.core.domain.entity.wallet.Wallet}.
 * <p>
 * <ul>
 *   <li>{@code PERSONAL} - standard individual user wallet</li>
 *   <li>{@code BUSINESS} - wallet tied to a business or merchant account</li>
 *   <li>{@code ESCROW}   - holds funds in trust until a condition is met</li>
 *   <li>{@code FLOAT}    - internal operational wallet used for platform liquidity</li>
 * </ul>
 * </p>
 */
public enum WalletType {
	PERSONAL,
	BUSINESS,
	ESCROW,
	FLOAT
}
