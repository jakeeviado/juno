/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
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
