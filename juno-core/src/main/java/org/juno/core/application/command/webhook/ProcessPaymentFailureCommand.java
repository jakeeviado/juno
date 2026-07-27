package org.juno.core.application.command.webhook;

/**
 * Command carrying payment failure details parsed from a payment gateway webhook.
 *
 * @param gatewayReference the unique gateway identifier (e.g., Payment Intent ID) for the failed transaction
 */
public record ProcessPaymentFailureCommand(
        String gatewayReference
) {}