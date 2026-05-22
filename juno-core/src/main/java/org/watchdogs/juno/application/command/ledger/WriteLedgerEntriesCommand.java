package org.watchdogs.juno.application.command.ledger;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record WriteLedgerEntriesCommand(
	   UUID       transactionId,
	   UUID       sourceWalletId,
	   UUID       destWalletId,
	   BigDecimal amount,
	   String     currency,
	   BigDecimal sourceBalance,
	   BigDecimal destBalance
) {}