package org.watchdogs.juno.domain.enums.wallet;

/**
 * Defines the type of {@link org.watchdogs.juno.domain.entity.wallet.Wallet}.
 * <p>
 * <ul>
 *   <li>{@code PERSONAL} - standard individual user wallet</li>
 *   <li>{@code BUSINESS} - wallet tied to a business or merchant account</li>
 *   <li>{@code ESCROW}   - holds funds in trust until a condition is met</li>
 *   <li>{@code FLOAT}    - internal operational wallet used for platform liquidity</li>
 * </ul>
 * </p>
 */
public enum WalletType {
	PERSONAL,
	BUSINESS,
	ESCROW,
	FLOAT
}
