package org.watchdogs.juno.infrastructure.web.dto.wallet;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.watchdogs.juno.domain.enums.wallet.Currency;
import org.watchdogs.juno.domain.enums.wallet.WalletType;

import java.util.UUID;

/**
 * Request DTO for creating a new {@link org.watchdogs.juno.domain.entity.wallet.Wallet}.
 */
@Setter
@Getter
public class CreateWalletRequestDTO {
	@NotNull(message = "ownerId is required")
	private UUID ownerId;

	@NotNull(message = "type is required")
	private WalletType type;

	@NotNull(message = "currency is required")
	private Currency currency;
}
