package org.juno.core.application.usecase.webhook;

import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.command.webhook.ProcessRefundCommand;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.port.ledger.LedgerRepository;
import org.juno.core.domain.port.transaction.TransactionRepository;
import org.juno.core.domain.service.ledger.WriteLedgerEntriesService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

/**
 * Application Use Case responsible for processing charge refund notifications.
 * <p>
 * Validates transaction state, verifies full-refund constraints, records reversal ledger entries,
 * and updates the transaction status to reversed.
 * </p>
 */
@Service
public class ProcessRefundUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProcessRefundUseCase.class);

    private final TransactionRepository transactionRepository;
    private final LedgerRepository ledgerRepository;
    private final WriteLedgerEntriesService writeLedgerEntriesService;
    private final UUID stripeFloatWalletId;

    public ProcessRefundUseCase(
            TransactionRepository transactionRepository,
            LedgerRepository ledgerRepository,
            WriteLedgerEntriesService writeLedgerEntriesService,
            @Value("${stripe.float-wallet-id}") UUID stripeFloatWalletId)
    {
        this.transactionRepository = transactionRepository;
        this.ledgerRepository = ledgerRepository;
        this.writeLedgerEntriesService = writeLedgerEntriesService;
        this.stripeFloatWalletId = stripeFloatWalletId;
    }

    /**
     * Executes the refund workflow for the given command.
     *
     * @param command the command containing gateway reference and refund amounts
     * @throws EntityNotFoundException if no transaction matches the gateway reference
     */
    @Transactional
    public void execute(ProcessRefundCommand command) {
        Transaction transaction = transactionRepository.findByGatewayReference(command.gatewayReference())
                .orElseThrow(EntityNotFoundException::new);

        if (transaction.getStatus() == TransactionStatus.REVERSED) {
            return;
        }

        if (transaction.getStatus() != TransactionStatus.COMPLETED) {
            log.warn("Received refund for transaction {} not in COMPLETED state (was {}); skipping",
                    transaction.getId(), transaction.getStatus());
            return;
        }

        // TODO: full-refund-only check, implement partial soon
        if (!Objects.equals(command.refundedAmount(), command.totalAmount())) {
            log.warn("Partial refund received for transaction {}; not yet supported, skipping", transaction.getId());
            return;
        }

        BigDecimal sourceBalance = ledgerRepository.computeBalanceByWalletId(transaction.getWalletId());
        BigDecimal destBalance   = ledgerRepository.computeBalanceByWalletId(stripeFloatWalletId);

        writeLedgerEntriesService.execute(new WriteLedgerEntriesCommand(
                transaction.getId(),
                transaction.getWalletId(),
                stripeFloatWalletId,
                transaction.getAmount(),
                transaction.getCurrency(),
                sourceBalance,
                destBalance
        ));

        transaction.reversed();
        transactionRepository.save(transaction);
    }
}