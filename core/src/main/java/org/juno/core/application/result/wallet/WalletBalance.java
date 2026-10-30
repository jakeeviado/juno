/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.application.result.wallet;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Result container representing a computed wallet balance derived from ledger entries.
 *
 * @param walletId unique wallet identifier.
 * @param balance the dynamically computed balance amount.
 * @param currency ISO currency code.
 * @param computedAt timestamp when the balance was calculated.
 */
public record WalletBalance(
    UUID walletId, BigDecimal balance, String currency, Instant computedAt) {}
