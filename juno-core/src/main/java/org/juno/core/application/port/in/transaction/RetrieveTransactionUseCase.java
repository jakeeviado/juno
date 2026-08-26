package org.juno.core.application.port.in.transaction;

import org.juno.core.domain.entity.transaction.Transaction;

import java.util.UUID;

/**
 * Domain service contract for retrieving transactions.
 * */
public interface RetrieveTransactionUseCase {

    /** Used to retrieve transaction details using transaction id */
    Transaction getTransactionDetails(UUID transactionId);
}
