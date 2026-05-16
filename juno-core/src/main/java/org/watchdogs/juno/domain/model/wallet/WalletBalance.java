package org.watchdogs.juno.domain.model.wallet;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Represents a computed wallet balance derived from ledger entries.
 */
public record WalletBalance(UUID walletId, BigDecimal balance, String currency, Instant computedAt) {}
