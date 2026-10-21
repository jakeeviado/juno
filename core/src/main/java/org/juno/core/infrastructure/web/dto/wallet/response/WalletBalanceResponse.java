/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.juno.core.infrastructure.web.dto.wallet.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;
import org.juno.core.application.result.wallet.WalletBalance;

/**
 * Response containing the computed balance of a {@link org.juno.core.domain.entity.wallet.Wallet}.
 *
 * <p>{@code computedAt} reflects the timestamp at which the balance was derived, since balance is
 * not stored directly but calculated from ledger entries.
 */
@Getter
@Builder
public class WalletBalanceResponse {
  private UUID walletId;
  private BigDecimal balance;
  private String currency;
  private Instant computedAt;

  /** Maps a {@link WalletBalance} domain model to a {@link WalletBalanceResponse}. */
  public static WalletBalanceResponse from(WalletBalance walletBalance) {
    return WalletBalanceResponse.builder()
        .walletId(walletBalance.walletId())
        .balance(walletBalance.balance())
        .currency(walletBalance.currency())
        .computedAt(walletBalance.computedAt())
        .build();
  }
}
