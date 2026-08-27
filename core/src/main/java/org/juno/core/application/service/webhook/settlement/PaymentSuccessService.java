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
import org.juno.core.application.command.webhook.PaymentSuccessCommand;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.application.port.in.webhook.settlement.PaymentSuccessUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Application Use Case responsible for processing successful payment intent notifications.
 * <p>
 * Updates the transaction status to completed and records ledger entries for net principal
 * settlement and fee distribution.
 * </p>
 */
@Service
public class PaymentSuccessService implements PaymentSuccessUseCase {

    private static final Logger log = LoggerFactory.getLogger(PaymentSuccessService.class);
    private final WriteLedgerEntriesUseCase writeLedgerEntriesUseCase;
    private final TransactionRepository transactionRepository;
    private final LedgerRepository ledgerRepository;

    /**
     * Constructs a new {@link PaymentSuccessService}.
     *
     * @param writeLedgerEntriesUseCase domain service for recording double-entry ledger records
     * @param transactionRepository     repository for managing transaction entities
     * @param ledgerRepository          repository for querying wallet balance states
     */
    public PaymentSuccessService(
            WriteLedgerEntriesUseCase writeLedgerEntriesUseCase,
            TransactionRepository transactionRepository,
            LedgerRepository ledgerRepository)
    {
        this.writeLedgerEntriesUseCase = writeLedgerEntriesUseCase;
        this.transactionRepository = transactionRepository;
        this.ledgerRepository = ledgerRepository;
    }

    /**
     * Executes the payment success workflow for the given command.
     *
     * @param command the command containing the gateway reference of the successful payment
     * @throws EntityNotFoundException if no transaction matches the gateway reference
     */
    @Transactional
    public void handleSuccessfulPayment(PaymentSuccessCommand command) {
        log.info("Processing payment success webhook for gateway reference: {}", command.gatewayReference());

        Transaction transaction = transactionRepository.findByGatewayReference(command.gatewayReference())
                .orElseThrow(() -> {
                    log.error("Transaction not found for gateway reference: {}", command.gatewayReference());
                    return new EntityNotFoundException();
                });

        if (transaction.getStatus() == TransactionStatus.COMPLETED) {
            log.info("Transaction {} for gateway reference {} is already COMPLETED; skipping processing",
                    transaction.getId(), command.gatewayReference());
            return;
        }

        BigDecimal feeAmount = transaction.getFeeAmount() != null ? transaction.getFeeAmount() : BigDecimal.ZERO;

        // Calculate the net amount to be credited to the target wallet
        BigDecimal netAmount = transaction.getAmount().subtract(feeAmount);

        BigDecimal sourceBalance = ledgerRepository.computeBalanceByWalletId(command.sourceFloatWalletId());
        BigDecimal destBalance   = ledgerRepository.computeBalanceByWalletId(transaction.getWalletId());

        writeLedgerEntriesUseCase.execute(new WriteLedgerEntriesCommand(
                transaction.getId(),
                command.sourceFloatWalletId(),
                transaction.getWalletId(),
                netAmount,
                transaction.getCurrency(),
                sourceBalance,
                destBalance
        ));

        if (feeAmount.compareTo(BigDecimal.ZERO) > 0 && command.feeWalletId() != null) {
            BigDecimal feeWalletBalance = ledgerRepository.computeBalanceByWalletId(command.feeWalletId());
            writeLedgerEntriesUseCase.execute(new WriteLedgerEntriesCommand(
                    transaction.getId(),
                    command.sourceFloatWalletId(),
                    command.feeWalletId(),
                    feeAmount,
                    transaction.getCurrency(),
                    sourceBalance,
                    feeWalletBalance
            ));
        }

        transaction.complete();
        transactionRepository.save(transaction);
        log.info("Successfully settled transaction {} (Net: {}, Fee: {}) {}; wallet {}",
                transaction.getId(), netAmount, feeAmount, transaction.getCurrency(), transaction.getWalletId());
    }
}