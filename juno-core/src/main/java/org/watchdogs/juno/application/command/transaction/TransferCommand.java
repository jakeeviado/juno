package org.watchdogs.juno.application.command.transaction;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferCommand(
	   UUID       sourceWalletId,
	   UUID       targetWalletId,
	   BigDecimal amount,
	   String     currency,
	   String     idempotencyKey
) {}
