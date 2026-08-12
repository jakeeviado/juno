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
package org.juno.core.application.service.webhook.settlement;

import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.webhook.RefundCommand;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.application.port.in.webhook.settlement.RefundUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Application Use Case responsible for processing charge refund notifications.
 * <p>
 * Validates transaction state, verifies full-refund constraints, records reversal ledger entries
 * (including fee adjustments), and updates the transaction status to reversed.
 * </p>
 */
@Service
public class RefundService implements RefundUseCase {

    private static final Logger log = LoggerFactory.getLogger(RefundService.class);

    private final TransactionRepository transactionRepository;
    private final LedgerRepository ledgerRepository;
    private final WriteLedgerEntriesUseCase writeLedgerEntriesUseCase;

    /**
     * Constructs a new {@link RefundService}.
     *
     * @param transactionRepository     repository for managing transaction entities
     * @param ledgerRepository          repository for querying wallet balance states
     * @param writeLedgerEntriesUseCase domain service for recording double-entry ledger records
     */
    public RefundService(
            TransactionRepository transactionRepository,
            LedgerRepository ledgerRepository,
            WriteLedgerEntriesUseCase writeLedgerEntriesUseCase)
    {
        this.transactionRepository = transactionRepository;
        this.ledgerRepository = ledgerRepository;
        this.writeLedgerEntriesUseCase = writeLedgerEntriesUseCase;
    }

    /**
     * Executes the refund workflow for the given command.
     *
     * @param command the command containing gateway reference, float wallet ID, and refund amounts
     * @throws EntityNotFoundException if no transaction matches the gateway reference
     */
    @Transactional
    public void handleRefund(RefundCommand command) {
        log.info("Processing refund webhook for gateway reference: {}", command.gatewayReference());

        Transaction transaction = transactionRepository.findByGatewayReference(command.gatewayReference())
                .orElseThrow(() -> {
                    log.error("Transaction not found for gateway reference: {}", command.gatewayReference());
                    return new EntityNotFoundException();
                });

        if (transaction.getStatus() == TransactionStatus.REVERSED) {
            log.info("Transaction {} for gateway reference {} is already REVERSED; skipping refund processing",
                    transaction.getId(), command.gatewayReference());
            return;
        }

        if (transaction.getStatus() != TransactionStatus.COMPLETED) {
            log.warn("Received refund for transaction {} not in COMPLETED state (was {}); skipping",
                    transaction.getId(), transaction.getStatus());
            return;
        }

        // TODO: full-refund-only check, implement partial soon
        if (!Objects.equals(command.refundedAmount(), command.totalAmount())) {
            log.warn("Partial refund received for transaction {}; refundedAmount={} totalAmount={}; not yet supported, skipping",
                    transaction.getId(), command.refundedAmount(), command.totalAmount());
            return;
        }

        BigDecimal originalFee = transaction.getFeeAmount() != null ? transaction.getFeeAmount() : BigDecimal.ZERO;

        // Total amount written to ledger (Principal + Original Fee)
        BigDecimal totalRefundAmount = transaction.getAmount().add(originalFee);

        BigDecimal sourceBalance = ledgerRepository.computeBalanceByWalletId(transaction.getWalletId());
        BigDecimal destBalance   = ledgerRepository.computeBalanceByWalletId(command.floatWalletId());

        writeLedgerEntriesUseCase.execute(new WriteLedgerEntriesCommand(
                transaction.getId(),
                transaction.getWalletId(),
                command.floatWalletId(),
                totalRefundAmount,
                transaction.getCurrency(),
                sourceBalance,
                destBalance
        ));

        transaction.reversed();
        transactionRepository.save(transaction);
        log.info("Successfully reversed transaction {} for total amount {} (Principal: {} + Fee: {}) {}",
                transaction.getId(), totalRefundAmount, transaction.getAmount(), originalFee, transaction.getCurrency());
    }
}
