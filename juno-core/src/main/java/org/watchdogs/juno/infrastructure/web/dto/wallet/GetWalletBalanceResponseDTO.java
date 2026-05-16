package org.watchdogs.juno.infrastructure.web.dto.wallet;

import lombok.Builder;
import lombok.Getter;
import org.watchdogs.juno.domain.model.wallet.WalletBalance;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class GetWalletBalanceResponseDTO {
	private UUID walletId;
	private BigDecimal balance;
	private String currency;
	private Instant computedAt;

	public static GetWalletBalanceResponseDTO from(WalletBalance walletBalance) {
		return GetWalletBalanceResponseDTO.builder()
			   .walletId(walletBalance.walletId())
			   .balance(walletBalance.balance())
			   .currency(walletBalance.currency())
			   .computedAt(walletBalance.computedAt())
			   .build();
	}
}
