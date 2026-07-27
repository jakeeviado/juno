package org.juno.core.application.command.webhook;

/**
 * Command carrying payment method attachment details parsed from a payment gateway webhook.
 *
 * @param paymentMethodId the unique identifier of the payment method
 * @param customerId the unique identifier of the gateway customer profile
 * @param cardBrand the card brand (e.g., visa, mastercard)
 * @param cardLast4 the last four digits of the card
 */
public record ProcessPaymentMethodAttachedCommand(
        String paymentMethodId,
        String customerId,
        String cardBrand,
        String cardLast4
) {}