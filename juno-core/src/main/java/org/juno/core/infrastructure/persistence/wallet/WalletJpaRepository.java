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
package org.juno.core.infrastructure.persistence.wallet;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletType;

import java.util.UUID;

@Repository
public interface WalletJpaRepository extends JpaRepository<Wallet, UUID> {
	boolean existsByOwnerIdAndTypeAndCurrency(UUID ownerId, WalletType type, Currency currency);
}
