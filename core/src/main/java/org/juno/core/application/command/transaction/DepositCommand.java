/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.command.transaction;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Command to deposit funds into a wallet from an external payment source.
 *
 * @param walletId target wallet ID to credit.
 * @param amount amount to deposit.
 * @param currency ISO 4217 currency code.
 * @param idempotencyKey unique key for idempotent execution.
 * @param source the payment method source token.
 */
public record DepositCommand(
    UUID walletId, BigDecimal amount, String currency, String idempotencyKey, String source) {}
