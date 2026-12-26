/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.webhook.settlement;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.webhook.RefundCommand;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.application.port.in.webhook.settlement.RefundUseCase;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.domain.port.repository.wallet.WalletRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for processing charge refund notifications.
 *
 * <p>Validates transaction state, verifies full-refund constraints, records reversal ledger
 * entries, and updates transaction statuses to reversed.
 */
@Service
public class RefundService implements RefundUseCase {

  private static final Logger log = LoggerFactory.getLogger(RefundService.class);

  private final TransactionRepository transactionRepository;
  private final LedgerRepository ledgerRepository;
  private final WriteLedgerEntriesUseCase writeLedgerEntriesUseCase;
  private final WalletRepository walletRepository;

  public RefundService(
      TransactionRepository transactionRepository,
      LedgerRepository ledgerRepository,
      WriteLedgerEntriesUseCase writeLedgerEntriesUseCase,
      WalletRepository walletRepository) {
    this.transactionRepository = transactionRepository;
    this.ledgerRepository = ledgerRepository;
    this.writeLedgerEntriesUseCase = writeLedgerEntriesUseCase;
    this.walletRepository = walletRepository;
  }

  @Transactional
  public void handleRefund(RefundCommand command) {
    log.info("Processing refund webhook for gateway reference: {}", command.gatewayReference());

    Transaction transaction =
        transactionRepository
            .findByGatewayReferenceForUpdate(command.gatewayReference())
            .orElseThrow(
                () -> {
                  log.error(
                      "Transaction not found for gateway reference: {}",
                      command.gatewayReference());
                  return new EntityNotFoundException();
                });

    if (transaction.getStatus() == TransactionStatus.REVERSED) {
      log.info(
          "Transaction {} for gateway reference {} is already REVERSED; skipping refund processing",
          transaction.getId(),
          command.gatewayReference());
      return;
    }

    if (transaction.getStatus() != TransactionStatus.COMPLETED) {
      log.warn(
          "Received refund for transaction {} not in COMPLETED state (was {}); skipping",
          transaction.getId(),
          transaction.getStatus());
      return;
    }

    // TODO: full-refund-only check, implement partial soon
    if (!Objects.equals(command.refundedAmount(), command.totalAmount())) {
      log.warn(
          "Partial refund received for transaction {}; refundedAmount={} totalAmount={}; not yet supported, skipping",
          transaction.getId(),
          command.refundedAmount(),
          command.totalAmount());
      return;
    }

    BigDecimal originalFee =
        transaction.getFeeAmount() != null ? transaction.getFeeAmount() : BigDecimal.ZERO;

    // Total amount written to ledger (Principal + Original Fee)
    BigDecimal totalRefundAmount = transaction.getAmount().add(originalFee);

    walletRepository.lockAllForUpdate(List.of(transaction.getWalletId(), command.floatWalletId()));

    BigDecimal sourceBalance = ledgerRepository.computeBalanceByWalletId(transaction.getWalletId());
    BigDecimal destBalance = ledgerRepository.computeBalanceByWalletId(command.floatWalletId());

    writeLedgerEntriesUseCase.execute(
        new WriteLedgerEntriesCommand(
            transaction.getId(),
            transaction.getWalletId(),
            command.floatWalletId(),
            totalRefundAmount,
            transaction.getCurrency(),
            sourceBalance,
            destBalance));

    transaction.reversed();
    transactionRepository.save(transaction);
    log.info(
        "Successfully reversed transaction {} for total amount {} (Principal: {} + Fee: {}) {}",
        transaction.getId(),
        totalRefundAmount,
        transaction.getAmount(),
        originalFee,
        transaction.getCurrency());
  }
}
