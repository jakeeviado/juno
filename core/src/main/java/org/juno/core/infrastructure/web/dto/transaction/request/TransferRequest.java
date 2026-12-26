/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.web.dto.transaction.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Getter;

@Getter
public class TransferRequest {

  @NotNull private UUID sourceWalletId;

  @NotNull private UUID targetWalletId;

  @NotNull @Positive private BigDecimal amount;

  @NotBlank private String currency;

  @NotBlank private String idempotencyKey;
}
