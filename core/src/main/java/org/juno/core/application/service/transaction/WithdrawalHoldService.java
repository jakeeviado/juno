/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.transaction;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.transaction.WithdrawCommand;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.application.port.in.transaction.WithdrawalHoldUseCase;
import org.juno.core.application.result.transaction.WithdrawalReservation;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.domain.port.repository.wallet.WalletRepository;
import org.juno.core.domain.validator.transaction.IdempotentRequest;
import org.juno.core.domain.validator.transaction.TransactionValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reserves, settles and releases the funds behind a withdrawal using a ledger hold.
 *
 * <p>Each public method is one short database transaction. They deliberately do not call the
 * payment gateway: {@link WithdrawService} sequences them around that call.
 *
 * <p>Lock order is always the transaction row first (when one already exists), then the wallets in
 * ascending id order, matching the webhook settlement services so the paths cannot deadlock.
 *
 * <p>Note the hold wallet is locked by every reservation, so reservations are serialised against
 * each other for the few milliseconds the reserving transaction lasts. That is the price of keeping
 * a single, always-balanced ledger; sharding the hold wallet per owner or per day removes the
 * hotspot if it ever matters.
 */
@Service
public class WithdrawalHoldService implements WithdrawalHoldUseCase {

  private static final Logger log = LoggerFactory.getLogger(WithdrawalHoldService.class);

  private final TransactionRepository transactionRepository;
  private final LedgerRepository ledgerRepository;
  private final WalletRepository walletRepository;
  private final WriteLedgerEntriesUseCase writeLedgerEntriesUseCase;
  private final TransactionValidator validator;
  private final UUID holdWalletId;

  public WithdrawalHoldService(
      TransactionRepository transactionRepository,
      LedgerRepository ledgerRepository,
      WalletRepository walletRepository,
      WriteLedgerEntriesUseCase writeLedgerEntriesUseCase,
      TransactionValidator validator,
      @Value("${juno.withdrawal-hold-wallet-id}") UUID holdWalletId) {
    this.transactionRepository = transactionRepository;
    this.ledgerRepository = ledgerRepository;
    this.walletRepository = walletRepository;
    this.writeLedgerEntriesUseCase = writeLedgerEntriesUseCase;
    this.validator = validator;
    this.holdWalletId = holdWalletId;
  }

  @Override
  @Transactional
  public WithdrawalReservation reserve(
      WithdrawCommand command, PaymentGatewayProvider provider, BigDecimal fee) {
    IdempotentRequest request =
        new IdempotentRequest(
            TransactionType.WITHDRAWAL,
            command.walletId(),
            null,
            command.amount(),
            command.currency());

    // Cheap path: a retry of a request we already recorded gets the original back, no locks taken.
    Optional<Transaction> replay =
        validator.findIdempotentReplay(command.idempotencyKey(), request);
    if (replay.isPresent()) {
      return WithdrawalReservation.replayOf(replay.get());
    }

    // Lock before reading any balance, so concurrent withdrawals and transfers on this wallet run
    // one after another instead of both passing the funds check against the same balance.
    walletRepository.lockAllForUpdate(List.of(command.walletId(), holdWalletId));

    // A concurrent request with the same key may have committed while we waited for the locks.
    replay = validator.findIdempotentReplay(command.idempotencyKey(), request);
    if (replay.isPresent()) {
      return WithdrawalReservation.replayOf(replay.get());
    }

    validator.validateWalletActive(command.walletId());
    validator.validateRequestCurrency(command.walletId(), command.currency());

    BigDecimal walletBalance = ledgerRepository.computeBalanceByWalletId(command.walletId());
    BigDecimal totalHeld = command.amount().add(fee);
    // The balance is ledger-derived, so it already excludes every other pending withdrawal.
    validator.validateSufficientFunds(walletBalance, totalHeld);

    Transaction withdrawal =
        transactionRepository.save(
            Transaction.builder()
                .idempotencyKey(command.idempotencyKey())
                .walletId(command.walletId())
                .type(TransactionType.WITHDRAWAL)
                .status(TransactionStatus.PENDING)
                .amount(command.amount())
                .feeAmount(fee)
                .currency(command.currency())
                .gatewayProvider(provider.getValue())
                .build());

    writeLedgerEntriesUseCase.execute(
        new WriteLedgerEntriesCommand(
            withdrawal.getId(),
            command.walletId(),
            holdWalletId,
            totalHeld,
            command.currency(),
            walletBalance,
            ledgerRepository.computeBalanceByWalletId(holdWalletId)));

    log.info(
        "Reserved {} (amount {} + fee {}) {} for withdrawal {} from wallet {}",
        totalHeld,
        command.amount(),
        fee,
        command.currency(),
        withdrawal.getId(),
        command.walletId());
    return WithdrawalReservation.created(withdrawal);
  }

  @Override
  @Transactional
  public Transaction attachGatewayReference(UUID transactionId, String gatewayReference) {
    Transaction withdrawal =
        transactionRepository
            .findByIdForUpdate(transactionId)
            .orElseThrow(EntityNotFoundException::new);
    withdrawal.setGatewayReference(gatewayReference);
    return transactionRepository.save(withdrawal);
  }

  @Override
  @Transactional
  public void release(UUID transactionId) {
    Optional<Transaction> pending = lockPendingWithdrawal(transactionId, "release");
    if (pending.isEmpty()) {
      return;
    }
    Transaction withdrawal = pending.get();
    BigDecimal totalHeld = totalHeld(withdrawal);

    walletRepository.lockAllForUpdate(List.of(withdrawal.getWalletId(), holdWalletId));

    writeLedgerEntriesUseCase.execute(
        new WriteLedgerEntriesCommand(
            withdrawal.getId(),
            holdWalletId,
            withdrawal.getWalletId(),
            totalHeld,
            withdrawal.getCurrency(),
            ledgerRepository.computeBalanceByWalletId(holdWalletId),
            ledgerRepository.computeBalanceByWalletId(withdrawal.getWalletId())));

    withdrawal.failed();
    transactionRepository.save(withdrawal);
    log.info(
        "Released {} {} held for withdrawal {} back to wallet {}",
        totalHeld,
        withdrawal.getCurrency(),
        withdrawal.getId(),
        withdrawal.getWalletId());
  }

  @Override
  @Transactional
  public void settle(UUID transactionId, UUID floatWalletId, UUID feeWalletId) {
    Objects.requireNonNull(floatWalletId, "float wallet id is required to settle a withdrawal");

    Optional<Transaction> pending = lockPendingWithdrawal(transactionId, "settle");
    if (pending.isEmpty()) {
      return;
    }
    Transaction withdrawal = pending.get();
    BigDecimal fee = feeOf(withdrawal);
    boolean chargesFee = fee.compareTo(BigDecimal.ZERO) > 0;
    if (chargesFee && feeWalletId == null) {
      // never drop a fee silently: the hold would never drain and the ledger would not add up
      throw new IllegalStateException("A fee wallet is required to settle a withdrawal with a fee");
    }

    walletRepository.lockAllForUpdate(
        Arrays.asList(holdWalletId, floatWalletId, chargesFee ? feeWalletId : null));

    BigDecimal holdBalance = ledgerRepository.computeBalanceByWalletId(holdWalletId);

    writeLedgerEntriesUseCase.execute(
        new WriteLedgerEntriesCommand(
            withdrawal.getId(),
            holdWalletId,
            floatWalletId,
            withdrawal.getAmount(),
            withdrawal.getCurrency(),
            holdBalance,
            ledgerRepository.computeBalanceByWalletId(floatWalletId)));

    if (chargesFee) {
      writeLedgerEntriesUseCase.execute(
          new WriteLedgerEntriesCommand(
              withdrawal.getId(),
              holdWalletId,
              feeWalletId,
              fee,
              withdrawal.getCurrency(),
              // the hold wallet already paid the principal above; chain from there
              holdBalance.subtract(withdrawal.getAmount()),
              ledgerRepository.computeBalanceByWalletId(feeWalletId)));
    }

    withdrawal.complete();
    transactionRepository.save(withdrawal);
    log.info(
        "Settled withdrawal {} (paid out {}, fee {}) {} from wallet {}",
        withdrawal.getId(),
        withdrawal.getAmount(),
        fee,
        withdrawal.getCurrency(),
        withdrawal.getWalletId());
  }

  /**
   * Locks the withdrawal row and returns it only if it is still PENDING. Anything else has already
   * been settled or released, so a repeat is a no-op rather than an error.
   */
  private Optional<Transaction> lockPendingWithdrawal(UUID transactionId, String action) {
    Transaction withdrawal =
        transactionRepository
            .findByIdForUpdate(transactionId)
            .orElseThrow(EntityNotFoundException::new);

    if (withdrawal.getType() != TransactionType.WITHDRAWAL) {
      throw new IllegalArgumentException("Transaction " + transactionId + " is not a withdrawal");
    }
    if (withdrawal.getStatus() != TransactionStatus.PENDING) {
      log.info(
          "Withdrawal {} is {}, not PENDING; skipping {}",
          transactionId,
          withdrawal.getStatus(),
          action);
      return Optional.empty();
    }
    return Optional.of(withdrawal);
  }

  private static BigDecimal feeOf(Transaction withdrawal) {
    return withdrawal.getFeeAmount() != null ? withdrawal.getFeeAmount() : BigDecimal.ZERO;
  }

  private static BigDecimal totalHeld(Transaction withdrawal) {
    return withdrawal.getAmount().add(feeOf(withdrawal));
  }
}
