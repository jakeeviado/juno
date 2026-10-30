/*
 * Juno Core: Digital Wallet and Payment Microservice
 * Copyright (C) 2026 Jake Viado
 */
package org.juno.core.application.service.transaction;

import java.math.BigDecimal;
import org.juno.core.application.command.fee.FeeCalculationContext;
import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.transaction.TransferCommand;
import org.juno.core.application.port.in.fee.FeeCalculationUseCase;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.application.port.in.transaction.TransferUseCase;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.event.transaction.PaymentCompletedEvent;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.domain.validator.transaction.TransactionValidator;
import org.juno.core.infrastructure.messaging.PaymentEventPublisher;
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

  public TransferService(
      TransactionRepository transactionRepository,
      LedgerRepository ledgerRepository,
      WriteLedgerEntriesUseCase writeLedgerEntriesUseCase,
      FeeCalculationUseCase feeCalculationUseCase,
      TransactionValidator validator,
      PaymentEventPublisher eventPublisher) {
    this.transactionRepository = transactionRepository;
    this.ledgerRepository = ledgerRepository;
    this.writeLedgerEntriesUseCase = writeLedgerEntriesUseCase;
    this.feeCalculationUseCase = feeCalculationUseCase;
    this.validator = validator;
    this.eventPublisher = eventPublisher;
  }

  // TODO: PREVENT RACE CONDITION (CONCURRENT WALLET TRANSFER)
  @Override
  @Transactional
  public Transaction transfer(TransferCommand command) {
    validator.validateIdempotencyKey(command.idempotencyKey());
    validator.validateNotSameWallet(command.sourceWalletId(), command.targetWalletId());
    validator.validateCurrencyMatch(command.sourceWalletId(), command.targetWalletId());
    validator.validateWalletActive(command.sourceWalletId());
    validator.validateWalletActive(command.targetWalletId());
    validator.validatePositiveAmount(command.amount());

    FeeCalculationContext feeContext =
        new FeeCalculationContext(
            null, "INTERNAL", TransactionType.TRANSFER, command.amount(), command.currency());

    BigDecimal fee = feeCalculationUseCase.calculateFee(feeContext);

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

    transaction.complete();
    Transaction completed = transactionRepository.save(transaction);

    eventPublisher.publishPaymentCompleted(PaymentCompletedEvent.of(completed));
    return completed;
  }
}
