package org.juno.core.application.command.wallet;

import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletType;

import java.util.UUID;

/**
 * Command representing the intent to create a new {@link org.juno.core.domain.entity.wallet.Wallet}.
 * @param ownerId  the UUID of the entity that will own the wallet
 * @param type     the {@link WalletType} of the wallet to create
 * @param currency the {@link Currency} the wallet will operate in
 * */
public record CreateWalletCommand(
        UUID ownerId,
        WalletType type,
        Currency currency
) {}
