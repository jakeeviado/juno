package org.watchdogs.juno.infrastructure.web.dto.wallet;

import lombok.Builder;
import lombok.Getter;
import org.watchdogs.juno.domain.entity.wallet.Wallet;

import java.util.Date;
import java.util.UUID;

/**
 * Response DTO returned after successfully creating a wallet.
 * <p>
 * Mapped from {@link org.watchdogs.juno.domain.entity.wallet.Wallet} via {@link #from(Wallet)}.
 * Exposes only the fields relevant to the client - internal fields like {@code deletedAt} are excluded.
 * </p>
 */
@Getter
@Builder
public class CreateWalletResponseDTO {
	private UUID walletId;
	private UUID ownerId;
	private String type;
	private String currency;
	private String status;
	private Date createdAt;

	/**
	 * Maps a {@link Wallet} domain entity to a {@link CreateWalletResponseDTO}.
	 */
	public static CreateWalletResponseDTO from(Wallet wallet) {
		return CreateWalletResponseDTO.builder()
			   .walletId(wallet.getId())
			   .ownerId(wallet.getOwnerId())
			   .type(wallet.getType().name())
			   .currency(wallet.getCurrency().name())
			   .status(wallet.getStatus().name())
			   .createdAt(wallet.getCreatedAt())
			   .build();
	}
}
