package org.juno.core.application.command.webhook;

/**
 * Command carrying refund details parsed from a payment gateway webhook.
 *
 * @param gatewayReference the unique gateway identifier (e.g., Payment Intent ID) associated with the charge
 * @param refundedAmount the specific amount being refunded in this event
 * @param totalAmount the total original amount of the charge
 */
public record ProcessRefundCommand(
        String gatewayReference,
        Long refundedAmount,
        Long totalAmount
) {}