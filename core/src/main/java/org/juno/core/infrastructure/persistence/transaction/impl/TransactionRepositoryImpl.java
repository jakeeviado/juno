/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.persistence.transaction.impl;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.juno.core.domain.common.PagedResult;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.model.TransactionFilter;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.infrastructure.persistence.transaction.TransactionJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

/** Spring Data JPA implementation of the outbound {@link TransactionRepository} domain port. */
@Repository
public class TransactionRepositoryImpl implements TransactionRepository {

  private final TransactionJpaRepository transactionJpaRepository;

  /**
   * Constructs a new {@code TransactionRepositoryImpl} with the given JPA repository dependency.*
   *
   * @param transactionJpaRepository the Spring Data JPA repository for transactions
   */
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
  public Optional<Transaction> findByIdForUpdate(UUID id) {
    return transactionJpaRepository.findByIdForUpdate(id);
  }

  @Override
  public Optional<Transaction> findByIdempotencyKey(String idempotencyKey) {
    return transactionJpaRepository.findByIdempotencyKey(idempotencyKey);
  }

  @Override
  public Optional<Transaction> findByGatewayReference(String gatewayRef) {
    return transactionJpaRepository.findByGatewayReference(gatewayRef);
  }

  @Override
  public Optional<Transaction> findByGatewayReferenceForUpdate(String gatewayRef) {
    return transactionJpaRepository.findByGatewayReferenceForUpdate(gatewayRef);
  }

  @Override
  public PagedResult<Transaction> findAll(TransactionFilter query) {
    Pageable pageable =
        PageRequest.of(query.page(), query.size(), Sort.by(Sort.Direction.DESC, "createdAt"));

    Specification<Transaction> spec =
        (root, q, cb) -> {
          List<Predicate> predicates = new ArrayList<>();

          if (query.walletId() != null) {
            predicates.add(
                cb.or(
                    cb.equal(root.get("walletId"), query.walletId()),
                    cb.equal(root.get("targetWalletId"), query.walletId())));
          }
          if (query.status() != null) {
            predicates.add(cb.equal(root.get("status"), query.status()));
          }
          if (query.type() != null) {
            predicates.add(cb.equal(root.get("type"), query.type()));
          }
          if (query.from() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), query.from()));
          }
          if (query.to() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), query.to()));
          }

          return cb.and(predicates.toArray(new Predicate[0]));
        };

    Page<Transaction> pageResult = transactionJpaRepository.findAll(spec, pageable);

    return new PagedResult<>(
        pageResult.getContent(),
        pageResult.getNumber(),
        pageResult.getSize(),
        pageResult.getTotalElements(),
        pageResult.getTotalPages());
  }
}
