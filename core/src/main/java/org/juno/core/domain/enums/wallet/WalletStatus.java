/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.enums.wallet;

/**
 * Represents the lifecycle status of a {@link org.juno.core.domain.entity.wallet.Wallet}.
 *
 * <p>Status transitions:
 *
 * <ul>
 *   <li>{@code ACTIVE} - a wallet is operational and can send/receive funds
 *   <li>{@code FROZEN} - a wallet is temporarily locked, no transactions allowed
 *   <li>{@code CLOSED} - a wallet is permanently closed and cannot be reopened
 * </ul>
 */
public enum WalletStatus {
  ACTIVE,
  FROZEN,
  CLOSED
}
