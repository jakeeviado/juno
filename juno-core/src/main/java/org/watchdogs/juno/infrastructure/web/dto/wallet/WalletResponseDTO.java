package org.watchdogs.juno.infrastructure.web.dto.wallet;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.watchdogs.juno.domain.entity.wallet.Wallet;

import java.util.Date;
import java.util.UUID;

@Getter
@Setter
@Builder
public class WalletResponseDTO {
	private UUID walletId;
	private UUID ownerId;
	private String type;
	private String currency;
	private String status;
	private Date createdAt;
	private Date updatedAt;

	/**
	 * Maps a {@link Wallet} domain entity to a {@link WalletResponseDTO}.
	 */
	public static WalletResponseDTO from(Wallet wallet) {
		return WalletResponseDTO.builder()
			   .walletId(wallet.getId())
			   .ownerId(wallet.getOwnerId())
			   .type(wallet.getType().name())
			   .currency(wallet.getCurrency().name())
			   .status(wallet.getStatus().name())
			   .createdAt(wallet.getCreatedAt())
			   .updatedAt(wallet.getUpdatedAt())
			   .build();
	}
}
