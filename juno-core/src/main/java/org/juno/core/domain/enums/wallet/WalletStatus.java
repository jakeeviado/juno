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
 * Represents the lifecycle status of a {@link org.juno.core.domain.entity.wallet.Wallet}.
 * <p>
 * Status transitions:
 * <ul>
 *   <li>{@code ACTIVE} - a wallet is operational and can send/receive funds</li>
 *   <li>{@code FROZEN} - a wallet is temporarily locked, no transactions allowed</li>
 *   <li>{@code CLOSED} - a wallet is permanently closed and cannot be reopened</li>
 * </ul>
 * </p>
 */
public enum WalletStatus {
	ACTIVE,
	FROZEN,
	CLOSED
}
