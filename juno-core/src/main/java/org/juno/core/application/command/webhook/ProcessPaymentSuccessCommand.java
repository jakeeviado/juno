package org.juno.core.application.command.webhook;

/**
 * Command carrying successful payment details parsed from a payment gateway webhook.
 *
 * @param gatewayReference the unique gateway identifier (e.g., Payment Intent ID) for the successful transaction
 */
public record ProcessPaymentSuccessCommand(
        String gatewayReference
) {}