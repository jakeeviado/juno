package org.watchdogs.juno.infrastructure.web.dto.transaction;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
public class TransferRequestDTO {

	@NotNull
	private UUID sourceWalletId;

	@NotNull
	private UUID targetWalletId;

	@NotNull
	@Positive
	private BigDecimal amount;

	@NotBlank
	private String currency;

	@NotBlank
	private String idempotencyKey;
}