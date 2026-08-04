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
package org.juno.core.application.usecase.webhook.settlement;

import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.webhook.RefundCommand;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.port.ledger.LedgerRepository;
import org.juno.core.domain.port.transaction.TransactionRepository;
import org.juno.core.domain.service.ledger.WriteLedgerEntriesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Application Use Case responsible for processing charge refund notifications.
 * <p>
 * Validates transaction state, verifies full-refund constraints, records reversal ledger entries,
 * and updates the transaction status to reversed.
 * </p>
 */
@Service
public class RefundUseCase {

    private static final Logger log = LoggerFactory.getLogger(RefundUseCase.class);

    private final TransactionRepository transactionRepository;
    private final LedgerRepository ledgerRepository;
    private final WriteLedgerEntriesService writeLedgerEntriesService;

    /**
     * Constructs a new {@link RefundUseCase}.
     *
     * @param transactionRepository     repository for managing transaction entities
     * @param ledgerRepository          repository for querying wallet balance states
     * @param writeLedgerEntriesService domain service for recording double-entry ledger records
     */
    public RefundUseCase(
            TransactionRepository transactionRepository,
            LedgerRepository ledgerRepository,
            WriteLedgerEntriesService writeLedgerEntriesService)
    {
        this.transactionRepository = transactionRepository;
        this.ledgerRepository = ledgerRepository;
        this.writeLedgerEntriesService = writeLedgerEntriesService;
    }

    /**
     * Executes the refund workflow for the given command.
     *
     * @param command the command containing gateway reference, float wallet ID, and refund amounts
     * @throws EntityNotFoundException if no transaction matches the gateway reference
     */
    @Transactional
    public void execute(RefundCommand command) {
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

        BigDecimal sourceBalance = ledgerRepository.computeBalanceByWalletId(transaction.getWalletId());
        BigDecimal destBalance   = ledgerRepository.computeBalanceByWalletId(command.floatWalletId());

        writeLedgerEntriesService.execute(new WriteLedgerEntriesCommand(
                transaction.getId(),
                transaction.getWalletId(),
                command.floatWalletId(),
                transaction.getAmount(),
                transaction.getCurrency(),
                sourceBalance,
                destBalance
        ));

        transaction.reversed();
        transactionRepository.save(transaction);
        log.info("Successfully reversed transaction {} for amount {} {}",
                transaction.getId(), transaction.getAmount(), transaction.getCurrency());
    }
}