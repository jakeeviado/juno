/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.model;

import java.time.Instant;
import java.util.UUID;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;

/**
 * Criteria and paging for looking up transactions. Any criterion left {@code null} is ignored.
 *
 * @param walletId matches transactions where this wallet is the source or the target
 * @param status only transactions in this status
 * @param type only transactions of this type
 * @param from only transactions created at or after this instant
 * @param to only transactions created at or before this instant
 * @param page zero-based page index
 * @param size page size, defaults to 20 when not positive
 */
public record TransactionFilter(
    UUID walletId,
    TransactionStatus status,
    TransactionType type,
    Instant from,
    Instant to,
    int page,
    int size) {

  public TransactionFilter {
    if (size <= 0) size = 20;
  }
}
