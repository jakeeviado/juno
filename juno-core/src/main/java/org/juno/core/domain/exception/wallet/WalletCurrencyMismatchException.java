package org.juno.core.domain.exception.wallet;

public class WalletCurrencyMismatchException extends RuntimeException {
	public WalletCurrencyMismatchException(Object sourceCurrency, Object targetCurrency) {
		super(String.format("Currency mismatch: source is %s, target is %s", sourceCurrency, targetCurrency));
	}
}
