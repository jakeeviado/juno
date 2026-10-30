/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.application.service.transaction;

import java.math.BigDecimal;
import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.transaction.ReverseTransactionCommand;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.application.port.in.transaction.ReverseTransactionUseCase;
import org.juno.core.application.result.transaction.ReversalTransactionResult;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.exception.transaction.TransactionAlreadyReversedException;
import org.juno.core.domain.exception.transaction.TransactionNotCompletedException;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for processing transaction reversals.
 *
 * <p>Validates transaction state, creates opposing reversal records, issues offsetting ledger
 * entries, and updates the original transaction status.
 */
@Service
public class ReverseTransactionService implements ReverseTransactionUseCase {

  private static final Logger log = LoggerFactory.getLogger(ReverseTransactionService.class);
  private final TransactionRepository transactionRepository;
  private final LedgerRepository ledgerRepository;
  private final WriteLedgerEntriesUseCase writeLedgerEntriesUseCase;

  public ReverseTransactionService(
      TransactionRepository transactionRepository,
      LedgerRepository ledgerRepository,
      WriteLedgerEntriesUseCase writeLedgerEntriesUseCase) {
    this.transactionRepository = transactionRepository;
    this.ledgerRepository = ledgerRepository;
    this.writeLedgerEntriesUseCase = writeLedgerEntriesUseCase;
  }

  @Override
  @Transactional
  public ReversalTransactionResult reverse(ReverseTransactionCommand reverseTransactionCommand) {

    Transaction originalTransaction =
        transactionRepository
            .findById(reverseTransactionCommand.transactionId())
            .orElseThrow(EntityNotFoundException::new);

    if (originalTransaction.getStatus() == TransactionStatus.REVERSED) {
      log.warn("Transaction {} is already reversed", originalTransaction.getId());
      throw new TransactionAlreadyReversedException();
    }

    if (originalTransaction.getStatus() != TransactionStatus.COMPLETED) {
      log.warn(
          "Transaction {} is not COMPLETED (was {}); cannot reverse",
          originalTransaction.getId(),
          originalTransaction.getStatus());
      throw new TransactionNotCompletedException();
    }

    BigDecimal originalFee =
        originalTransaction.getFeeAmount() != null
            ? originalTransaction.getFeeAmount()
            : BigDecimal.ZERO;

    BigDecimal totalRefundAmount = originalTransaction.getAmount().add(originalFee);

    BigDecimal sourceBalance =
        ledgerRepository.computeBalanceByWalletId(originalTransaction.getTargetWalletId());
    BigDecimal destBalance =
        ledgerRepository.computeBalanceByWalletId(originalTransaction.getWalletId());

    Transaction reversal =
        Transaction.createReversal(
            originalTransaction.getTargetWalletId(),
            originalTransaction.getWalletId(),
            totalRefundAmount,
            originalTransaction.getCurrency(),
            originalTransaction.getId());
    reversal = transactionRepository.save(reversal);

    writeLedgerEntriesUseCase.execute(
        new WriteLedgerEntriesCommand(
            reversal.getId(),
            originalTransaction.getTargetWalletId(),
            originalTransaction.getWalletId(),
            totalRefundAmount,
            originalTransaction.getCurrency(),
            sourceBalance,
            destBalance));

    originalTransaction.markReversed(reversal.getId());
    transactionRepository.save(originalTransaction);

    log.info(
        "Reversed transaction {} -> reversal transaction {} (Principal: {}, Fee Refunded: {})",
        originalTransaction.getId(),
        reversal.getId(),
        originalTransaction.getAmount(),
        originalFee);

    return new ReversalTransactionResult(
        reversal.getId(),
        originalTransaction.getId(),
        reversal.getAmount(),
        reversal.getCurrency(),
        TransactionType.REVERSAL,
        reversal.getStatus(),
        reversal.getCreatedAt());
  }
}
