/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.application.command.webhook;

/**
 * Command carrying payment failure details parsed from a payment gateway webhook.
 *
 * @param gatewayReference the unique gateway identifier for the failed transaction
 */
public record PaymentFailureCommand(String gatewayReference) {}
