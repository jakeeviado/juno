/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.webhook.settlement;

import java.math.BigDecimal;
import java.util.Arrays;
import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.webhook.PaymentSuccessCommand;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.application.port.in.transaction.WithdrawalHoldUseCase;
import org.juno.core.application.port.in.webhook.settlement.PaymentSuccessUseCase;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.domain.port.repository.wallet.WalletRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for processing successful payment intent notifications.
 *
 * <p>Updates transaction statuses to completed and records ledger entries for net principal
 * settlement and fee distribution. Withdrawals are settled from their funds hold instead, see
 * {@link WithdrawalHoldUseCase#settle}.
 */
@Service
public class PaymentSuccessService implements PaymentSuccessUseCase {

  private static final Logger log = LoggerFactory.getLogger(PaymentSuccessService.class);
  private final WriteLedgerEntriesUseCase writeLedgerEntriesUseCase;
  private final TransactionRepository transactionRepository;
  private final LedgerRepository ledgerRepository;
  private final WalletRepository walletRepository;
  private final WithdrawalHoldUseCase withdrawalHoldUseCase;

  public PaymentSuccessService(
      WriteLedgerEntriesUseCase writeLedgerEntriesUseCase,
      TransactionRepository transactionRepository,
      LedgerRepository ledgerRepository,
      WalletRepository walletRepository,
      WithdrawalHoldUseCase withdrawalHoldUseCase) {
    this.writeLedgerEntriesUseCase = writeLedgerEntriesUseCase;
    this.transactionRepository = transactionRepository;
    this.ledgerRepository = ledgerRepository;
    this.walletRepository = walletRepository;
    this.withdrawalHoldUseCase = withdrawalHoldUseCase;
  }

  @Transactional
  public void handleSuccessfulPayment(PaymentSuccessCommand command) {
    log.info(
        "Processing payment success webhook for gateway reference: {}", command.gatewayReference());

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

    if (transaction.getType() == TransactionType.WITHDRAWAL) {
      // The money already left the wallet when the withdrawal was reserved; this confirms the
      // payout and drains the hold. It is a no-op unless the withdrawal is still PENDING.
      withdrawalHoldUseCase.settle(
          transaction.getId(), command.sourceFloatWalletId(), command.feeWalletId());
      return;
    }

    if (transaction.getStatus() == TransactionStatus.COMPLETED) {
      log.info(
          "Transaction {} for gateway reference {} is already COMPLETED; skipping processing",
          transaction.getId(),
          command.gatewayReference());
      return;
    }

    BigDecimal feeAmount =
        transaction.getFeeAmount() != null ? transaction.getFeeAmount() : BigDecimal.ZERO;

    // Calculate the net amount to be credited to the target wallet
    BigDecimal netAmount = transaction.getAmount().subtract(feeAmount);

    boolean chargesFee = feeAmount.compareTo(BigDecimal.ZERO) > 0 && command.feeWalletId() != null;

    // The transaction row is already locked, so a duplicate webhook waits here and then sees
    // COMPLETED. Lock the wallets too before reading balances.
    walletRepository.lockAllForUpdate(
        Arrays.asList(
            command.sourceFloatWalletId(),
            transaction.getWalletId(),
            chargesFee ? command.feeWalletId() : null));

    BigDecimal sourceBalance =
        ledgerRepository.computeBalanceByWalletId(command.sourceFloatWalletId());
    BigDecimal destBalance = ledgerRepository.computeBalanceByWalletId(transaction.getWalletId());

    writeLedgerEntriesUseCase.execute(
        new WriteLedgerEntriesCommand(
            transaction.getId(),
            command.sourceFloatWalletId(),
            transaction.getWalletId(),
            netAmount,
            transaction.getCurrency(),
            sourceBalance,
            destBalance));

    if (chargesFee) {
      BigDecimal feeWalletBalance =
          ledgerRepository.computeBalanceByWalletId(command.feeWalletId());
      writeLedgerEntriesUseCase.execute(
          new WriteLedgerEntriesCommand(
              transaction.getId(),
              command.sourceFloatWalletId(),
              command.feeWalletId(),
              feeAmount,
              transaction.getCurrency(),
              // the float wallet already paid netAmount in the entry above; chain from there
              sourceBalance.subtract(netAmount),
              feeWalletBalance));
    }

    transaction.complete();
    transactionRepository.save(transaction);
    log.info(
        "Successfully settled transaction {} (Net: {}, Fee: {}) {}; wallet {}",
        transaction.getId(),
        netAmount,
        feeAmount,
        transaction.getCurrency(),
        transaction.getWalletId());
  }
}
