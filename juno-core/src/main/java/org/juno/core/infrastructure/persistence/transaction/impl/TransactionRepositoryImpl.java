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
package org.juno.core.infrastructure.persistence.transaction.impl;

import org.springframework.stereotype.Repository;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.port.transaction.TransactionRepository;
import org.juno.core.infrastructure.persistence.transaction.TransactionJpaRepository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class TransactionRepositoryImpl implements TransactionRepository {

	private final TransactionJpaRepository transactionJpaRepository;

	public TransactionRepositoryImpl(TransactionJpaRepository transactionJpaRepository) {
		this.transactionJpaRepository = transactionJpaRepository;
	}

	@Override
	public Transaction save(Transaction transaction) {
		return transactionJpaRepository.save(transaction);
	}

	@Override
	public Optional<Transaction> findById(UUID id) {
		return transactionJpaRepository.findById(id);
	}

	@Override
	public Optional<Transaction> findByIdempotencyKey(String idempotencyKey) {
		return transactionJpaRepository.findByIdempotencyKey(idempotencyKey);
	}

	@Override
	public Optional<Transaction> findByGatewayReference(String gatewayRef) {
		return transactionJpaRepository.findByGatewayReference(gatewayRef);
	}
}
