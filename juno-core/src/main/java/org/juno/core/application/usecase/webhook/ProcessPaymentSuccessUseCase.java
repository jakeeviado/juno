/*
 * Juno Core - Payment & Wallet Engine
 * Copyright (C) 2026 Jake Viado (oomkilled)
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
package org.juno.core.application.usecase.webhook;

import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.webhook.ProcessPaymentSuccessCommand;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.port.ledger.LedgerRepository;
import org.juno.core.domain.port.transaction.TransactionRepository;
import org.juno.core.domain.service.ledger.WriteLedgerEntriesService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Application Use Case responsible for processing successful payment intent notifications.
 * <p>
 * Updates the transaction status to completed and records the corresponding ledger entries.
 * </p>
 */
@Service
public class ProcessPaymentSuccessUseCase {

    private final WriteLedgerEntriesService writeLedgerEntriesService;
    private final TransactionRepository transactionRepository;
    private final LedgerRepository ledgerRepository;
    private final UUID stripeFloatWalletId;

    public ProcessPaymentSuccessUseCase(
            WriteLedgerEntriesService writeLedgerEntriesService,
            TransactionRepository transactionRepository,
            LedgerRepository ledgerRepository,
            @Value("${stripe.float-wallet-id}") UUID stripeFloatWalletId)
    {
        this.writeLedgerEntriesService = writeLedgerEntriesService;
        this.transactionRepository = transactionRepository;
        this.ledgerRepository = ledgerRepository;
        this.stripeFloatWalletId = stripeFloatWalletId;
    }

    /**
     * Executes the payment success workflow for the given command.
     *
     * @param command the command containing the gateway reference of the successful payment
     * @throws EntityNotFoundException if no transaction matches the gateway reference
     */
    @Transactional
    public void execute(ProcessPaymentSuccessCommand command) {
        Transaction transaction = transactionRepository.findByGatewayReference(command.gatewayReference())
                .orElseThrow(EntityNotFoundException::new);

        if (transaction.getStatus() == TransactionStatus.COMPLETED) {
            return;
        }

        BigDecimal sourceBalance = ledgerRepository.computeBalanceByWalletId(stripeFloatWalletId);
        BigDecimal destBalance   = ledgerRepository.computeBalanceByWalletId(transaction.getWalletId());

        writeLedgerEntriesService.execute(new WriteLedgerEntriesCommand(
                transaction.getId(),
                stripeFloatWalletId,
                transaction.getWalletId(),
                transaction.getAmount(),
                transaction.getCurrency(),
                sourceBalance,
                destBalance
        ));

        transaction.complete();
        transactionRepository.save(transaction);
    }
}