/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.common;

import java.util.List;

public record PagedResult<T>(
    List<T> content, int page, int size, long totalElements, int totalPages) {
  public static <T> PagedResult<T> empty(int page, int size) {
    return new PagedResult<>(List.of(), page, size, 0, 0);
  }
}
