/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.application.command.transaction;

import java.util.UUID;

/**
 * Command to initiate a transaction reversal.
 *
 * @param transactionId target transaction ID to be reversed
 */
public record ReverseTransactionCommand(UUID transactionId) {}
