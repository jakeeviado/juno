package org.watchdogs.juno.infrastructure.web.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.watchdogs.juno.application.command.transaction.DepositCommand;
import org.watchdogs.juno.application.command.transaction.TransferCommand;
import org.watchdogs.juno.domain.entity.transaction.Transaction;
import org.watchdogs.juno.domain.service.transaction.DepositService;
import org.watchdogs.juno.domain.service.transaction.TransferService;
import org.watchdogs.juno.domain.service.transaction.WithdrawService;
import org.watchdogs.juno.infrastructure.web.common.ApiResponse;
import org.watchdogs.juno.infrastructure.web.dto.transaction.DepositRequestDTO;
import org.watchdogs.juno.infrastructure.web.dto.transaction.TransactionResponseDTO;
import org.watchdogs.juno.infrastructure.web.dto.transaction.TransferRequestDTO;
import org.watchdogs.juno.infrastructure.web.dto.transaction.WithdrawRequestDTO;

/**
 * REST controller for transaction operations.
 * */
@RestController
@RequestMapping("/api/v1/transaction")
public class TransactionController {

	private final DepositService depositService;
	private final WithdrawService withdrawService;
	private final TransferService transferService;

	public TransactionController(DepositService depositService, WithdrawService withdrawService, TransferService transferService) {
		this.depositService = depositService;
		this.withdrawService = withdrawService;
		this.transferService = transferService;
	}

	/**
	 * Deposits funds into a wallet.
	 * Returns 409 Conflict if the idempotency key already exists.
	 * */
	@PostMapping("/deposit")
	public ResponseEntity<ApiResponse<TransactionResponseDTO>> deposit(@Valid @RequestBody DepositRequestDTO request) {
		DepositCommand command = new DepositCommand(
				request.getWalletId(),
				request.getAmount(),
				request.getCurrency(),
				request.getIdempotencyKey(),
				request.getSource()
		);
		Transaction transaction = depositService.deposit(command);
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(ApiResponse.success(HttpStatus.CREATED.value(), "Deposit initiated", TransactionResponseDTO.from(transaction)));
	}

	/**
	 * Withdraws funds from a wallet.
	 * Returns 409 Conflict if the idempotency key already exists.
	 * */
	@PostMapping("/withdraw")
	public ResponseEntity<ApiResponse<TransactionResponseDTO>> withdraw(@Valid @RequestBody WithdrawRequestDTO request) {
		Transaction transaction = withdrawService.withdraw(
			   request.getWalletId(),
			   request.getAmount(),
			   request.getCurrency(),
			   request.getIdempotencyKey()
		);
		return ResponseEntity
			   .status(HttpStatus.CREATED)
			   .body(ApiResponse.success(HttpStatus.CREATED.value(), "Withdrawal successful", TransactionResponseDTO.from(transaction)));
	}

	/**
	 * Transfers funds between wallets.
	 * Returns 409 Conflict if the idempotency key already exists.
	 * Returns 404 Not Found if either wallet does not exist.
	 * Returns 422 Unprocessable Entity if either wallet is FROZEN or CLOSED, or insufficient funds.
	 * Returns 400 Bad Request if wallets have different currencies or are the same wallet.
	 */
	@PostMapping("/transfer")
	public ResponseEntity<ApiResponse<TransactionResponseDTO>> transfer(@Valid @RequestBody TransferRequestDTO request) {
		Transaction transaction = transferService.transfer(
			   new TransferCommand(
					 request.getSourceWalletId(),
					 request.getTargetWalletId(),
					 request.getAmount(),
					 request.getCurrency(),
					 request.getIdempotencyKey()
			   )
		);
		return ResponseEntity
			   .ok(ApiResponse.success(HttpStatus.OK.value(), "Transfer completed successfully", TransactionResponseDTO.from(transaction)));
	}
}