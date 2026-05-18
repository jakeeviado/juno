package org.watchdogs.juno.domain.exception.transaction;

import java.math.BigDecimal;
import java.util.UUID;

public class InsufficientFundsException extends RuntimeException {
	public InsufficientFundsException(UUID walletId, BigDecimal available, BigDecimal required) {
		super(String.format("Insufficient funds in wallet %s: available %s, required %s", walletId, available, required));
	}
}
