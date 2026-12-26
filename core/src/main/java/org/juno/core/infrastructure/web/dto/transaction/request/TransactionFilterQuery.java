/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.web.dto.transaction.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.Instant;
import java.util.UUID;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.model.TransactionFilter;
import org.springframework.format.annotation.DateTimeFormat;

public record TransactionFilterQuery(
    UUID walletId,
    TransactionStatus status,
    TransactionType type,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
    @Min(value = 0, message = "Page index cannot be negative") int page,
    @Min(value = 1, message = "Page size must be at least 1")
        @Max(value = 100, message = "Page size cannot exceed 100")
        int size) {
  public TransactionFilterQuery {
    if (size <= 0) size = 20;
  }

  /** Converts this HTTP query into the domain's filter. */
  public TransactionFilter toFilter() {
    return new TransactionFilter(walletId, status, type, from, to, page, size);
  }
}
