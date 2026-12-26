/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.infrastructure.web.controller.transaction;

import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.juno.core.application.command.transaction.DepositCommand;
import org.juno.core.application.command.transaction.TransferCommand;
import org.juno.core.application.command.transaction.WithdrawCommand;
import org.juno.core.application.port.in.transaction.*;
import org.juno.core.domain.common.PagedResult;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.infrastructure.web.common.ApiResponse;
import org.juno.core.infrastructure.web.dto.transaction.request.DepositRequest;
import org.juno.core.infrastructure.web.dto.transaction.request.TransactionFilterQuery;
import org.juno.core.infrastructure.web.dto.transaction.request.TransferRequest;
import org.juno.core.infrastructure.web.dto.transaction.request.WithdrawRequest;
import org.juno.core.infrastructure.web.dto.transaction.response.TransactionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** REST controller for transaction operations. */
@RestController
@RequestMapping("/api/v1/transaction")
public class TransactionController {

  private final DepositUseCase depositUseCase;
  private final WithdrawUseCase withdrawUseCase;
  private final TransferUseCase transferUseCase;
  private final RetrieveTransactionUseCase retrieveTransactionUseCase;
  private final GetTransactionHistoryUseCase getTransactionHistoryUseCase;

  public TransactionController(
      DepositUseCase depositUseCase,
      WithdrawUseCase withdrawUseCase,
      TransferUseCase transferUseCase,
      RetrieveTransactionUseCase retrieveTransactionUseCase,
      GetTransactionHistoryUseCase getTransactionHistoryUseCase) {
    this.depositUseCase = depositUseCase;
    this.withdrawUseCase = withdrawUseCase;
    this.transferUseCase = transferUseCase;
    this.retrieveTransactionUseCase = retrieveTransactionUseCase;
    this.getTransactionHistoryUseCase = getTransactionHistoryUseCase;
  }

  /**
   * Deposits funds into a wallet. Retrying the same request returns the original transaction;
   * reusing the idempotency key for a different request returns 409 Conflict.
   */
  @PostMapping("/deposit")
  public ResponseEntity<ApiResponse<TransactionResponse>> deposit(
      @Valid @RequestBody DepositRequest request) {
    DepositCommand command =
        new DepositCommand(
            request.getWalletId(),
            request.getAmount(),
            request.getCurrency(),
            request.getIdempotencyKey(),
            request.getSource());
    Transaction transaction = depositUseCase.deposit(command);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(ApiResponse.ok(TransactionResponse.from(transaction), "Deposit initiated"));
  }

  /**
   * Withdraws funds from a wallet. Retrying the same request returns the original transaction;
   * reusing the idempotency key for a different request returns 409 Conflict.
   */
  @PostMapping("/withdraw")
  public ResponseEntity<ApiResponse<TransactionResponse>> withdraw(
      @Valid @RequestBody WithdrawRequest request) {
    Transaction transaction =
        withdrawUseCase.withdraw(
            new WithdrawCommand(
                request.getWalletId(),
                request.getAmount(),
                request.getCurrency(),
                request.getIdempotencyKey(),
                request.getSource()));
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(ApiResponse.ok(TransactionResponse.from(transaction), "Withdrawal successful"));
  }

  /**
   * Transfers funds between wallets. Retrying the same request returns the original transaction;
   * reusing the idempotency key for a different request returns 409 Conflict.
   */
  @PostMapping("/transfer")
  public ResponseEntity<ApiResponse<TransactionResponse>> transfer(
      @Valid @RequestBody TransferRequest request) {
    Transaction transaction =
        transferUseCase.transfer(
            new TransferCommand(
                request.getSourceWalletId(),
                request.getTargetWalletId(),
                request.getAmount(),
                request.getCurrency(),
                request.getIdempotencyKey()));
    return ResponseEntity.ok(
        ApiResponse.ok(TransactionResponse.from(transaction), "Transfer completed successfully"));
  }

  /** Retrieves transaction details via transactionId */
  @GetMapping("/{id}")
  public ResponseEntity<ApiResponse<TransactionResponse>> getTransactionDetails(
      @PathVariable UUID transactionId) {
    Transaction transaction = retrieveTransactionUseCase.getTransactionDetails(transactionId);
    return ResponseEntity.ok(
        ApiResponse.ok(
            TransactionResponse.from(transaction), "Transaction details retrieved successfully"));
  }

  /** Retrieves transactions in paginated response */
  @GetMapping
  public ResponseEntity<ApiResponse<PagedResult<TransactionResponse>>> getTransactionHistory(
      @Valid @ModelAttribute TransactionFilterQuery query) {
    PagedResult<Transaction> history =
        getTransactionHistoryUseCase.getTransactionHistory(query.toFilter());
    List<TransactionResponse> content =
        history.content().stream().map(TransactionResponse::from).toList();
    PagedResult<TransactionResponse> responsePayload =
        new PagedResult<>(
            content, history.page(), history.size(), history.totalElements(), history.totalPages());
    return ResponseEntity.ok(
        ApiResponse.ok(responsePayload, "Transactions retrieved successfully"));
  }

  // TODO: REMOVE THIS HERE
  //  @PostMapping("/{id}/reverse")
  //  public ResponseEntity<ApiResponse<ReversalTransactionResult>> reverse(@PathVariable UUID id) {
  //    var result = reverseTransactionUseCase.reverse(new ReverseTransactionCommand(id));
  //    return ResponseEntity.ok(ApiResponse.ok(result, "Transaction reversed successfully"));
  //  }
}
