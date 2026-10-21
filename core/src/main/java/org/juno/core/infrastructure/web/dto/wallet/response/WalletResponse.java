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
