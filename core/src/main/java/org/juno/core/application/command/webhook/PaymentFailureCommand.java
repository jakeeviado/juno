/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.command.webhook;

/**
 * Command carrying payment failure details parsed from a payment gateway webhook.
 *
 * @param gatewayReference the unique gateway identifier for the failed transaction
 */
public record PaymentFailureCommand(String gatewayReference) {}
