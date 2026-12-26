/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.transaction;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.UUID;
import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.transaction.ReverseTransactionCommand;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.application.port.in.transaction.ReverseTransactionUseCase;
import org.juno.core.application.result.transaction.ReversalTransactionResult;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.exception.transaction.InsufficientFundsException;
import org.juno.core.domain.exception.transaction.TransactionAlreadyReversedException;
import org.juno.core.domain.exception.transaction.TransactionNotCompletedException;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.domain.port.repository.wallet.WalletRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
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
  private final WalletRepository walletRepository;
  private final UUID feeWalletId;

  public ReverseTransactionService(
      TransactionRepository transactionRepository,
      LedgerRepository ledgerRepository,
      WriteLedgerEntriesUseCase writeLedgerEntriesUseCase,
      WalletRepository walletRepository,
      @Value("${juno.fee-wallet-id}") UUID feeWalletId) {
    this.transactionRepository = transactionRepository;
    this.ledgerRepository = ledgerRepository;
    this.writeLedgerEntriesUseCase = writeLedgerEntriesUseCase;
    this.walletRepository = walletRepository;
    this.feeWalletId = feeWalletId;
  }

  @Override
  @Transactional
  public ReversalTransactionResult reverse(ReverseTransactionCommand reverseTransactionCommand) {

    Transaction originalTransaction =
        transactionRepository
            .findByIdForUpdate(reverseTransactionCommand.transactionId())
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

    BigDecimal principal = originalTransaction.getAmount();
    BigDecimal totalRefundAmount = principal.add(originalFee);
    boolean refundsFee = originalFee.compareTo(BigDecimal.ZERO) > 0;
    if (refundsFee && feeWalletId == null) {
      throw new IllegalStateException("juno.fee-wallet-id must be configured to refund fees");
    }

    walletRepository.lockAllForUpdate(
        Arrays.asList(
            originalTransaction.getTargetWalletId(),
            originalTransaction.getWalletId(),
            refundsFee ? feeWalletId : null));

    // The receiver only ever got the principal, so that is all they can be asked to give back.
    BigDecimal receiverBalance =
        ledgerRepository.computeBalanceByWalletId(originalTransaction.getTargetWalletId());
    BigDecimal senderBalance =
        ledgerRepository.computeBalanceByWalletId(originalTransaction.getWalletId());

    if (receiverBalance.compareTo(principal) < 0) {
      log.warn(
          "Cannot reverse transaction {}: receiving wallet {} holds {} but must return {}",
          originalTransaction.getId(),
          originalTransaction.getTargetWalletId(),
          receiverBalance,
          principal);
      throw new InsufficientFundsException();
    }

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
            principal,
            originalTransaction.getCurrency(),
            receiverBalance,
            senderBalance));

    if (refundsFee) {
      // The fee goes back to the sender from the fee wallet, where the transfer put it.
      writeLedgerEntriesUseCase.execute(
          new WriteLedgerEntriesCommand(
              reversal.getId(),
              feeWalletId,
              originalTransaction.getWalletId(),
              originalFee,
              originalTransaction.getCurrency(),
              ledgerRepository.computeBalanceByWalletId(feeWalletId),
              senderBalance.add(principal)));
    }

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
