package org.juno.core.application.usecase.webhook;

import org.juno.core.application.command.webhook.ProcessPaymentFailureCommand;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.exception.layers.domain.EntityNotFoundException;
import org.juno.core.domain.port.transaction.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application Use Case responsible for processing failed payment intent notifications.
 * <p>
 * Updates the associated transaction status to failed if it has not already
 * reached a terminal state.
 * </p>
 */
@Service
public class ProcessPaymentFailureUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProcessPaymentFailureUseCase.class);
    private final TransactionRepository transactionRepository;

    public ProcessPaymentFailureUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    /**
     * Executes the payment failure workflow for the given command.
     *
     * @param command the command containing the gateway reference of the failed payment
     * @throws EntityNotFoundException if no transaction matches the gateway reference
     */
    @Transactional
    public void execute(ProcessPaymentFailureCommand command) {
        Transaction transaction = transactionRepository.findByGatewayReference(command.gatewayReference())
                .orElseThrow(EntityNotFoundException::new);

        if (transaction.getStatus() == TransactionStatus.COMPLETED || transaction.getStatus() == TransactionStatus.FAILED) {
            return;
        }

        transaction.failed();
        transactionRepository.save(transaction);
    }
}