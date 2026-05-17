package org.watchdogs.juno.infrastructure.persistence.transaction.impl;

import org.springframework.stereotype.Repository;
import org.watchdogs.juno.domain.entity.transaction.Transaction;
import org.watchdogs.juno.domain.port.transaction.TransactionRepository;
import org.watchdogs.juno.infrastructure.persistence.transaction.TransactionJpaRepository;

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
}
