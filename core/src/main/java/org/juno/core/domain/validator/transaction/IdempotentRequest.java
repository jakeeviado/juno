/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.validator.transaction;

import java.math.BigDecimal;
import java.util.UUID;
import org.juno.core.domain.enums.transaction.TransactionType;

/**
 * The details of a money-moving request that identify it for idempotency. Two requests with the
 * same idempotency key are the same request only if all of these match.
 *
 * @param type the kind of transaction requested
 * @param walletId the wallet money leaves (transfer, withdrawal) or arrives in (deposit)
 * @param targetWalletId the receiving wallet for transfers, otherwise {@code null}
 * @param amount the requested amount
 * @param currency the requested currency code
 */
public record IdempotentRequest(
    TransactionType type, UUID walletId, UUID targetWalletId, BigDecimal amount, String currency) {}
