package org.juno.core.application.service.transaction;

import org.juno.core.application.port.in.transaction.RetrieveTransactionUseCase;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.exception.transaction.TransactionNotFound;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

/** Service implementation for retrieving transaction details. */
@Service
public class RetrieveTransactionDetailsService implements RetrieveTransactionUseCase {

    private final TransactionRepository transactionRepository;

    public RetrieveTransactionDetailsService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    public Transaction getTransactionDetails(UUID transactionId) {
        return transactionRepository.findById(transactionId).orElseThrow(TransactionNotFound::new);
    }
}
