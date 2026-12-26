/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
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
