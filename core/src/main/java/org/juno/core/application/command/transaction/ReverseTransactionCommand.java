/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.command.transaction;

import java.util.UUID;

/**
 * Command to initiate a transaction reversal.
 *
 * @param transactionId target transaction ID to be reversed
 */
public record ReverseTransactionCommand(UUID transactionId) {}
