/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.application.service.transaction;

import org.juno.core.application.port.in.transaction.GetTransactionHistoryUseCase;
import org.juno.core.domain.common.PagedResult;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.infrastructure.web.dto.transaction.request.TransactionFilterQuery;
import org.springframework.stereotype.Service;

/** Application service for retrieving paginated transaction history. */
@Service
public class GetTransactionHistoryService implements GetTransactionHistoryUseCase {

  private final TransactionRepository transactionRepository;

  public GetTransactionHistoryService(TransactionRepository transactionRepository) {
    this.transactionRepository = transactionRepository;
  }

  @Override
  public PagedResult<Transaction> getTransactionHistory(TransactionFilterQuery query) {
    return transactionRepository.findAll(query);
  }
}
