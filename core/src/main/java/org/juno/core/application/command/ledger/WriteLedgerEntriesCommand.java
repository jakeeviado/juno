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
package org.juno.core.application.command.ledger;

import java.math.BigDecimal;
import java.util.UUID;
import lombok.Builder;

/**
 * Command to record double-entry ledger entries for a transaction.
 *
 * @param transactionId associated transaction ID.
 * @param sourceWalletId debit wallet ID.
 * @param destWalletId credit wallet ID.
 * @param amount transfer amount.
 * @param currency ISO 4217 currency code.
 * @param sourceBalance pre-transaction balance for the source wallet.
 * @param destBalance pre-transaction balance for the target wallet.
 */
// TODO: rename inconsistent source and dest naming
@Builder
public record WriteLedgerEntriesCommand(
    UUID transactionId,
    UUID sourceWalletId,
    UUID destWalletId,
    BigDecimal amount,
    String currency,
    BigDecimal sourceBalance,
    BigDecimal destBalance) {}
