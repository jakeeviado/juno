/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.service.transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.juno.core.application.command.fee.FeeCalculationContext;
import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.transaction.TransferCommand;
import org.juno.core.application.port.in.fee.FeeCalculationUseCase;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.application.port.in.transaction.TransferUseCase;
import org.juno.core.application.port.out.event.PaymentEventPublisher;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.event.transaction.PaymentCompletedEvent;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.domain.port.repository.wallet.WalletRepository;
import org.juno.core.domain.validator.transaction.IdempotentRequest;
import org.juno.core.domain.validator.transaction.TransactionValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for executing peer-to-peer wallet transfer operations.
 *
 * <p>Coordinates validation, balance checks, double-entry ledger execution, transaction completion,
 * and event publication.
 */
@Service
public class TransferService implements TransferUseCase {

  private final TransactionRepository transactionRepository;
  private final LedgerRepository ledgerRepository;
  private final WriteLedgerEntriesUseCase writeLedgerEntriesUseCase;
  private final FeeCalculationUseCase feeCalculationUseCase;
  private final TransactionValidator validator;
  private final PaymentEventPublisher eventPublisher;
  private final WalletRepository walletRepository;
  private final UUID feeWalletId;

  public TransferService(
      TransactionRepository transactionRepository,
      LedgerRepository ledgerRepository,
      WriteLedgerEntriesUseCase writeLedgerEntriesUseCase,
      FeeCalculationUseCase feeCalculationUseCase,
      TransactionValidator validator,
      PaymentEventPublisher eventPublisher,
      WalletRepository walletRepository,
      @Value("${juno.fee-wallet-id}") UUID feeWalletId) {
    this.transactionRepository = transactionRepository;
    this.ledgerRepository = ledgerRepository;
    this.writeLedgerEntriesUseCase = writeLedgerEntriesUseCase;
    this.feeCalculationUseCase = feeCalculationUseCase;
    this.validator = validator;
    this.eventPublisher = eventPublisher;
    this.walletRepository = walletRepository;
    this.feeWalletId = feeWalletId;
  }

  @Override
  @Transactional
  public Transaction transfer(TransferCommand command) {
    IdempotentRequest request =
        new IdempotentRequest(
            TransactionType.TRANSFER,
            command.sourceWalletId(),
            command.targetWalletId(),
            command.amount(),
            command.currency());

    // Replay: a retry of a request we already processed gets the original result back.
    Optional<Transaction> replay =
        validator.findIdempotentReplay(command.idempotencyKey(), request);
    if (replay.isPresent()) {
      return replay.get();
    }

    validator.validateNotSameWallet(command.sourceWalletId(), command.targetWalletId());
    validator.validatePositiveAmount(command.amount());

    FeeCalculationContext feeContext =
        new FeeCalculationContext(
            null, "INTERNAL", TransactionType.TRANSFER, command.amount(), command.currency());

    BigDecimal fee = feeCalculationUseCase.calculateFee(feeContext);
    boolean chargesFee = fee.compareTo(BigDecimal.ZERO) > 0;
    if (chargesFee && feeWalletId == null) {
      // never drop a fee silently: the ledger would no longer match what was validated and stored
      throw new IllegalStateException("juno.fee-wallet-id must be configured to charge fees");
    }

    // Lock every wallet money moves through BEFORE reading any state or balance, so concurrent
    // transfers on the same wallet run one after another instead of both passing the funds check.
    walletRepository.lockAllForUpdate(
        chargesFee
            ? List.of(command.sourceWalletId(), command.targetWalletId(), feeWalletId)
            : List.of(command.sourceWalletId(), command.targetWalletId()));

    // A concurrent request with the same key may have committed while we waited for the locks.
    replay = validator.findIdempotentReplay(command.idempotencyKey(), request);
    if (replay.isPresent()) {
      return replay.get();
    }

    validator.validateCurrencyMatch(command.sourceWalletId(), command.targetWalletId());
    validator.validateRequestCurrency(command.sourceWalletId(), command.currency());
    validator.validateWalletActive(command.sourceWalletId());
    validator.validateWalletActive(command.targetWalletId());

    BigDecimal sourceBalance = ledgerRepository.computeBalanceByWalletId(command.sourceWalletId());
    BigDecimal destBalance = ledgerRepository.computeBalanceByWalletId(command.targetWalletId());

    BigDecimal totalDebitAmount = command.amount().add(fee);
    validator.validateSufficientFunds(sourceBalance, totalDebitAmount);

    Transaction transaction =
        transactionRepository.save(
            Transaction.builder()
                .idempotencyKey(command.idempotencyKey())
                .walletId(command.sourceWalletId())
                .targetWalletId(command.targetWalletId())
                .type(TransactionType.TRANSFER)
                .status(TransactionStatus.PENDING)
                .amount(command.amount())
                .feeAmount(fee)
                .currency(command.currency())
                .build());

    writeLedgerEntriesUseCase.execute(
        new WriteLedgerEntriesCommand(
            transaction.getId(),
            command.sourceWalletId(),
            command.targetWalletId(),
            command.amount(),
            command.currency(),
            sourceBalance,
            destBalance));

    if (chargesFee) {
      // The sender pays amount + fee: the fee leaves their wallet and lands in the fee wallet.
      writeLedgerEntriesUseCase.execute(
          new WriteLedgerEntriesCommand(
              transaction.getId(),
              command.sourceWalletId(),
              feeWalletId,
              fee,
              command.currency(),
              sourceBalance.subtract(command.amount()),
              ledgerRepository.computeBalanceByWalletId(feeWalletId)));
    }

    transaction.complete();
    Transaction completed = transactionRepository.save(transaction);

    eventPublisher.publishPaymentCompleted(PaymentCompletedEvent.of(completed));
    return completed;
  }
}
