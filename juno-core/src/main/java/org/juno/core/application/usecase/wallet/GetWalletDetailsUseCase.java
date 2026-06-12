/*
 * Juno Core - Payment & Wallet Engine
 * Copyright (C) 2026 Jake Viado (oomkilled)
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
package org.juno.core.application.usecase.wallet;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.exception.wallet.WalletNotFoundException;
import org.juno.core.domain.port.wallet.WalletRepository;
import org.juno.core.domain.service.wallet.GetWalletDetailsService;

import java.util.UUID;

/**
 * Use case for retrieving the owner's wallet details.
 */
@Service
@Transactional(readOnly = true)
public class GetWalletDetailsUseCase implements GetWalletDetailsService {

	private final WalletRepository walletRepository;

	public GetWalletDetailsUseCase(WalletRepository walletRepository) {
		this.walletRepository = walletRepository;
	}

	/** {@inheritDoc} */
	@Override
	public Wallet getDetails(UUID walletId) {
		return walletRepository.findById(walletId).orElseThrow(WalletNotFoundException::new);
	}
}
