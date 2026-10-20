/*
 * Juno Core - Payment & Wallet Engine
 * Copyright (C) 2026 Jake Viado
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.juno.core.application.service.wallet;

import org.juno.core.application.command.wallet.CreateWalletCommand;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.application.factory.wallet.WalletFactory;
import org.juno.core.domain.port.repository.wallet.WalletRepository;
import org.juno.core.application.port.in.wallet.CreateWalletUseCase;
import org.juno.core.application.validator.wallet.WalletValidator;

/**
 * Use case for creating a new {@link Wallet}.
 * <p>
 * Orchestrates duplicate validation, wallet construction, and persistence
 * as a single atomic operation. The entire method runs within one transaction -
 * if persistence fails, the validation and construction are rolled back.
 * </p>
 * <p>
 * Do not inject or call this class directly, depend on {@link CreateWalletUseCase} instead.
 * Bean wiring is handled in {@code WalletUseCaseConfig}.
 * </p>
 */
@Service
@Transactional
public class CreateWalletService implements CreateWalletUseCase {
    private final WalletRepository walletRepository;
    private final WalletValidator walletValidator;
    private final WalletFactory walletFactory;

    public CreateWalletService(WalletRepository walletRepository, WalletValidator walletValidator, WalletFactory walletFactory) {
        this.walletRepository = walletRepository;
        this.walletValidator = walletValidator;
        this.walletFactory = walletFactory;
    }

    @Override
    public Wallet createWallet(CreateWalletCommand createWalletCommand) {
        walletValidator.validateNoDuplicate(createWalletCommand.ownerId(), createWalletCommand.type(), createWalletCommand.currency());
        Wallet wallet = walletFactory.create(createWalletCommand);
        return walletRepository.save(wallet);
    }
}
