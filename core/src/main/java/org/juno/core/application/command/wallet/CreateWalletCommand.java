/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * SPDX-License-Identifier: AGPL-3.0-only
 */
package org.juno.core.application.command.wallet;

import java.util.UUID;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletType;

/**
 * Command to create a new wallet.
 *
 * @param ownerId owner entity ID.
 * @param type the {@link WalletType}.
 * @param currency the operating {@link Currency}.
 */
public record CreateWalletCommand(UUID ownerId, WalletType type, Currency currency) {}
