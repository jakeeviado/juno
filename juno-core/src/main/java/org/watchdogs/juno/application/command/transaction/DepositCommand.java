package org.watchdogs.juno.application.command.transaction;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Command object carrying the input required to initiate a deposit.
 *
 * @param walletId        the UUID of the destination wallet; must not be {@code null}
 * @param amount          the amount to deposit; must be positive
 * @param currency        the ISO 4217 currency code (e.g. {@code "PHP"}, {@code "USD"})
 * @param idempotencyKey  a client-generated unique key to ensure exactly-once processing;
 *                        must not be blank
 * @param source          the PayMongo payment method source token (e.g. {@code "GCASH"},
 *                        {@code "card"}); provided by the client after tokenization
 * */
public record DepositCommand(
        UUID       walletId,
        BigDecimal amount,
        String     currency,
	    String     idempotencyKey,
		String     source
) {}
