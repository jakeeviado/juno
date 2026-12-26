/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.web.dto.wallet.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Date;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.juno.core.domain.entity.wallet.Wallet;

/**
 * Response representing the current state of a {@link Wallet}.
 *
 * <p>Used for both wallet retrieval and creation endpoints. Fields marked with
 * {@code @JsonInclude(NON_NULL)} are omitted from the serialized JSON when null (notably {@code
 * updatedAt}), which is excluded on freshly created wallets that have never been modified.
 */
@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WalletResponse {
  private UUID walletId;
  private UUID ownerId;
  private String type;
  private String currency;
  private String status;
  private Date createdAt;
  private Date updatedAt;

  /**
   * Maps a {@link Wallet} domain entity to a {@link WalletResponse}.
   *
   * <p>{@code updatedAt} is only included in the response when the wallet has been modified after
   * creation — i.e. when it differs from {@code createdAt}. If the wallet has never been updated,
   * {@code updatedAt} is omitted from the serialized JSON entirely via
   * {@code @JsonInclude(NON_NULL)}.
   */
  public static WalletResponse from(Wallet wallet) {
    return WalletResponse.builder()
        .walletId(wallet.getId())
        .ownerId(wallet.getOwnerId())
        .type(wallet.getType().name())
        .currency(wallet.getCurrency().name())
        .status(wallet.getStatus().name())
        .createdAt(wallet.getCreatedAt())
        .updatedAt(
            wallet.getUpdatedAt() != null && !wallet.getUpdatedAt().equals(wallet.getCreatedAt())
                ? wallet.getUpdatedAt()
                : null)
        .build();
  }
}
