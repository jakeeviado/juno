/*
 * Juno Core - Payment & Wallet Engine
 * Copyright (C) 2026 Jake Viado
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.juno.core.application.service.transaction;

import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.transaction.ReverseTransactionCommand;
import org.juno.core.application.result.transaction.ReversalTransactionResult;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.exception.transaction.TransactionAlreadyReversedException;
import org.juno.core.domain.exception.transaction.TransactionNotCompletedException;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.application.port.in.transaction.ReverseTransactionUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Service implementation for processing transaction reversals.
 * <p>
 * Ensures business validations are met (verifies existence, status, and prior non-reversal),
 * generates an opposing transaction record including original fee refunds, records double-entry
 * offsetting ledger entries, and updates the state of the original transaction.
 * </p>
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
            WriteLedgerEntriesUseCase writeLedgerEntriesUseCase)
    {
        this.transactionRepository = transactionRepository;
        this.ledgerRepository = ledgerRepository;
        this.writeLedgerEntriesUseCase = writeLedgerEntriesUseCase;
    }

    @Override
    @Transactional
    public ReversalTransactionResult reverse(ReverseTransactionCommand reverseTransactionCommand) {

        Transaction originalTransaction = transactionRepository.findById(reverseTransactionCommand.transactionId())
                .orElseThrow(EntityNotFoundException::new);

        if (originalTransaction.getStatus() == TransactionStatus.REVERSED) {
            log.warn("Transaction {} is already reversed", originalTransaction.getId());
            throw new TransactionAlreadyReversedException();
        }

        if (originalTransaction.getStatus() != TransactionStatus.COMPLETED) {
            log.warn("Transaction {} is not COMPLETED (was {}); cannot reverse", originalTransaction.getId(), originalTransaction.getStatus());
            throw new TransactionNotCompletedException();
        }

        BigDecimal originalFee = originalTransaction.getFeeAmount() != null ? originalTransaction.getFeeAmount() : BigDecimal.ZERO;

        BigDecimal totalRefundAmount = originalTransaction.getAmount().add(originalFee);

        BigDecimal sourceBalance = ledgerRepository.computeBalanceByWalletId(originalTransaction.getTargetWalletId());
        BigDecimal destBalance   = ledgerRepository.computeBalanceByWalletId(originalTransaction.getWalletId());

        Transaction reversal = Transaction.createReversal(
                originalTransaction.getTargetWalletId(),
                originalTransaction.getWalletId(),
                totalRefundAmount,
                originalTransaction.getCurrency(),
                originalTransaction.getId()
        );
        reversal = transactionRepository.save(reversal);

        writeLedgerEntriesUseCase.execute(new WriteLedgerEntriesCommand(
                reversal.getId(),
                originalTransaction.getTargetWalletId(),
                originalTransaction.getWalletId(),
                totalRefundAmount,
                originalTransaction.getCurrency(),
                sourceBalance,
                destBalance
        ));

        originalTransaction.markReversed(reversal.getId());
        transactionRepository.save(originalTransaction);

        log.info("Reversed transaction {} -> reversal transaction {} (Principal: {}, Fee Refunded: {})",
                originalTransaction.getId(), reversal.getId(), originalTransaction.getAmount(), originalFee);

        return new ReversalTransactionResult(
                reversal.getId(),
                originalTransaction.getId(),
                reversal.getAmount(),
                reversal.getCurrency(),
                TransactionType.REVERSAL,
                reversal.getStatus(),
                reversal.getCreatedAt()
        );
    }
}