package org.juno.core.application.port.in.transaction;

import org.juno.core.domain.common.PagedResult;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.infrastructure.web.dto.transaction.request.TransactionFilterQuery;

/**
 * Domain service contract for retrieving paginated transactions.
 * */
public interface GetTransactionHistoryUseCase {

    /** Used to retrieve transactions */
    PagedResult<Transaction> getTransactionHistory(TransactionFilterQuery query);
}