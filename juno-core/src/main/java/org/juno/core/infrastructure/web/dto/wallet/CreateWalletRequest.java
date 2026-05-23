package org.juno.core.infrastructure.web.dto.wallet;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletType;

import java.util.UUID;

// TODO: Check usage of this, being used in use case which should not be
/**
 * Request DTO for creating a new {@link org.juno.core.domain.entity.wallet.Wallet}.
 */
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
