package org.juno.core.infrastructure.web.dto.wallet;

import lombok.Builder;
import lombok.Getter;
import org.juno.core.domain.model.wallet.WalletBalance;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class GetWalletBalanceResponse {
	private UUID walletId;
	private BigDecimal balance;
	private String currency;
	private Instant computedAt;

	public static GetWalletBalanceResponse from(WalletBalance walletBalance) {
		return GetWalletBalanceResponse.builder()
			   .walletId(walletBalance.walletId())
			   .balance(walletBalance.balance())
			   .currency(walletBalance.currency())
			   .computedAt(walletBalance.computedAt())
			   .build();
	}
}
