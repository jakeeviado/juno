/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.core.application.command.transaction;

import java.util.UUID;

/**
 * Command to initiate a transaction reversal.
 *
 * @param transactionId target transaction ID to be reversed
 */
public record ReverseTransactionCommand(UUID transactionId) {}
