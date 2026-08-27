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
package org.juno.core.infrastructure.web.controller.transaction;

import jakarta.validation.Valid;
import org.juno.core.application.command.transaction.ReverseTransactionCommand;
import org.juno.core.application.command.transaction.WithdrawCommand;
import org.juno.core.application.port.in.transaction.*;
import org.juno.core.application.result.transaction.ReversalTransactionResult;
import org.juno.core.domain.common.PagedResult;
import org.juno.core.infrastructure.web.dto.transaction.request.TransactionFilterQuery;
import org.juno.core.infrastructure.web.dto.wallet.response.WalletBalanceResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.juno.core.application.command.transaction.DepositCommand;
import org.juno.core.application.command.transaction.TransferCommand;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.infrastructure.web.common.ApiResponse;
import org.juno.core.infrastructure.web.dto.transaction.request.DepositRequest;
import org.juno.core.infrastructure.web.dto.transaction.response.TransactionResponse;
import org.juno.core.infrastructure.web.dto.transaction.request.TransferRequest;
import org.juno.core.infrastructure.web.dto.transaction.request.WithdrawRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * REST controller for transaction operations.
 * */
@RestController
@RequestMapping("/api/v1/transaction")
public class TransactionController {

    private final DepositUseCase depositUseCase;
    private final WithdrawUseCase withdrawUseCase;
    private final TransferUseCase transferUseCase;
    private final ReverseTransactionUseCase reverseTransactionUseCase;
    private final RetrieveTransactionUseCase retrieveTransactionUseCase;
    private final GetTransactionHistoryUseCase getTransactionHistoryUseCase;

    public TransactionController(DepositUseCase depositUseCase, WithdrawUseCase withdrawUseCase, TransferUseCase transferUseCase, ReverseTransactionUseCase reverseTransactionUseCase, RetrieveTransactionUseCase retrieveTransactionUseCase, GetTransactionHistoryUseCase getTransactionHistoryUseCase) {
        this.depositUseCase = depositUseCase;
        this.withdrawUseCase = withdrawUseCase;
        this.transferUseCase = transferUseCase;
        this.reverseTransactionUseCase = reverseTransactionUseCase;
        this.retrieveTransactionUseCase = retrieveTransactionUseCase;
        this.getTransactionHistoryUseCase = getTransactionHistoryUseCase;
    }

    /**
     * Deposits funds into a wallet.
     * Returns 409 Conflict if the idempotency key already exists.
     * */
    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<TransactionResponse>> deposit(@Valid @RequestBody DepositRequest request) {
        DepositCommand command = new DepositCommand(
                request.getWalletId(),
                request.getAmount(),
                request.getCurrency(),
                request.getIdempotencyKey(),
                request.getSource()
        );
        Transaction transaction = depositUseCase.deposit(command);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok(TransactionResponse.from(transaction), "Deposit initiated"));
    }

    /**
     * Withdraws funds from a wallet.
     * Returns 409 Conflict if the idempotency key already exists.
     * */
    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<TransactionResponse>> withdraw(@Valid @RequestBody WithdrawRequest request) {
        Transaction transaction = withdrawUseCase.withdraw(
                new WithdrawCommand(
                        request.getWalletId(),
                        request.getAmount(),
                        request.getCurrency(),
                        request.getIdempotencyKey(),
                        request.getSource()
                )
        );
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok(TransactionResponse.from(transaction), "Withdrawal successful"));
    }

    /**
     * Transfers funds between wallets.
     * Returns 409 Conflict if the idempotency key already exists.
     * Returns 404 Not Found if either wallet does not exist.
     * Returns 422 Unprocessable Content if either wallet is FROZEN or CLOSED, or insufficient funds.
     * Returns 400 Bad Request if wallets have different currencies or are the same wallet.
     */
    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<TransactionResponse>> transfer(@Valid @RequestBody TransferRequest request) {
        Transaction transaction = transferUseCase.transfer(
                new TransferCommand(
                        request.getSourceWalletId(),
                        request.getTargetWalletId(),
                        request.getAmount(),
                        request.getCurrency(),
                        request.getIdempotencyKey()
                )
        );
        return ResponseEntity
                .ok(ApiResponse.ok(TransactionResponse.from(transaction), "Transfer completed successfully"));
    }

    /**
     * Retrieves transaction details via transactionId
     * */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TransactionResponse>> getTransactionDetails(@PathVariable UUID transactionId) {
        Transaction transaction = retrieveTransactionUseCase.getTransactionDetails(transactionId);
        return ResponseEntity.ok(ApiResponse.ok(TransactionResponse.from(transaction), "Transaction details retrieved successfully"));
    }

    /** Retrieves transactions in paginated response */
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResult<TransactionResponse>>> getTransactionHistory(@Valid @ModelAttribute TransactionFilterQuery query) {
        PagedResult<Transaction> history = getTransactionHistoryUseCase.getTransactionHistory(query);
        List<TransactionResponse> content = history.content().stream()
                .map(TransactionResponse::from)
                .toList();
        PagedResult<TransactionResponse> responsePayload = new PagedResult<>(
                content,
                history.page(),
                history.size(),
                history.totalElements(),
                history.totalPages()
        );
        return ResponseEntity.ok(ApiResponse.ok(responsePayload, "Transactions retrieved successfully"));
    }


    // TODO: REMOVE THIS HERE
    @PostMapping("/{id}/reverse")
    public ResponseEntity<ApiResponse<ReversalTransactionResult>> reverse(@PathVariable UUID id) {
        var result = reverseTransactionUseCase.reverse(new ReverseTransactionCommand(id));
        return ResponseEntity.ok(ApiResponse.ok(result, "Transaction reversed successfully"));
    }
}