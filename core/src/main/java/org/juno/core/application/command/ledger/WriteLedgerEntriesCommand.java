/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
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
