package org.watchdogs.juno.domain.enums.wallet;

/**
 * Represents the lifecycle status of a {@link org.watchdogs.juno.domain.entity.wallet.Wallet}.
 * <p>
 * Status transitions:
 * <ul>
 *   <li>{@code ACTIVE} - a wallet is operational and can send/receive funds</li>
 *   <li>{@code FROZEN} - a wallet is temporarily locked, no transactions allowed</li>
 *   <li>{@code CLOSED} - a wallet is permanently closed and cannot be reopened</li>
 * </ul>
 * </p>
 */
public enum WalletStatus {
	ACTIVE,
	FROZEN,
	CLOSED
}
