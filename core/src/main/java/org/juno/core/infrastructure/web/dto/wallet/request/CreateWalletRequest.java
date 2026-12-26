/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.web.dto.wallet.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletType;

/** Request for creating a new {@link org.juno.core.domain.entity.wallet.Wallet}. */
@Setter
@Getter
public class CreateWalletRequest {
  @NotNull(message = "ownerId is required")
  private UUID ownerId;

  @NotNull(message = "type is required")
  private WalletType type;

  @NotNull(message = "currency is required")
  private Currency currency;
}
