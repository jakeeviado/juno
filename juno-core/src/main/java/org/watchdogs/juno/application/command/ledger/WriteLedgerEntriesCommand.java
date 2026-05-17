package org.watchdogs.juno.application.command.ledger;

import java.math.BigDecimal;
import java.util.UUID;

public record WriteLedgerEntriesCommand(
	   UUID       transactionId,
	   UUID       sourceWalletId,
	   UUID       destWalletId,
	   BigDecimal amount,
	   String     currency,
	   BigDecimal sourceBalance,
	   BigDecimal destBalance
) {}