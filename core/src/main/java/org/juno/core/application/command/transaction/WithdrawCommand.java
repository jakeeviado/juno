/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.command.transaction;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Command to initiate a wallet withdrawal operation.
 *
 * @param walletId source wallet ID to debit.
 * @param amount withdrawal amount.
 * @param currency ISO 4217 currency code.
 * @param idempotencyKey unique key for idempotent execution.
 * @param source payout method token or external destination account.
 */
public record WithdrawCommand(
    UUID walletId, BigDecimal amount, String currency, String idempotencyKey, String source) {}
