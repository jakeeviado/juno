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
package org.juno.core.application.command.ledger;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Command containing the required details to create double-entry ledger records for a transaction.
 * <p>
 * Passed to {@link org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase} to generate
 * balanced debit and credit entries across affected wallet ledgers along with pre-calculated balances.
 * </p>
 *
 * @param transactionId     the unique identifier of the transaction associated with these ledger entries
 * @param sourceWalletId    the unique identifier of the source (debit) wallet
 * @param destWalletId      the unique identifier of the destination (credit) wallet
 * @param amount            the monetary amount being transferred or recorded
 * @param currency          the ISO currency code of the transaction amount
 * @param sourceBalance     the pre-calculated running balance of the source wallet prior to entry creation
 * @param destBalance       the pre-calculated running balance of the destination wallet prior to entry creation
 */
@Builder
public record WriteLedgerEntriesCommand(
	   UUID       transactionId,
	   UUID       sourceWalletId,
	   UUID       destWalletId,
	   BigDecimal amount,
	   String     currency,
	   BigDecimal sourceBalance,
	   BigDecimal destBalance
) {}