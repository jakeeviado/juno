/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.core.domain.enums.wallet;

/**
 * Defines the type of {@link org.juno.core.domain.entity.wallet.Wallet}.
 *
 * <p>
 *
 * <ul>
 *   <li>{@code PERSONAL} - standard individual user wallet
 *   <li>{@code BUSINESS} - wallet tied to a business or merchant account
 *   <li>{@code ESCROW} - holds funds in trust until a condition is met
 *   <li>{@code FLOAT} - internal operational wallet used for platform liquidity
 * </ul>
 */
public enum WalletType {
  PERSONAL,
  BUSINESS,
  ESCROW,
  FLOAT
}
