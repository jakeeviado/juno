package org.watchdogs.juno.infrastructure.web.dto.transaction;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
public class DepositRequestDTO {

	@NotNull
	private UUID walletId;

	@NotNull
	@Positive
	private BigDecimal amount;

	@NotBlank
	private String currency;

	@NotBlank
	private String idempotencyKey;

	@NotBlank
	private String source;
}
