package org.juno.core.infrastructure.web.controller;

import jakarta.validation.Valid;
import org.juno.core.application.command.wallet.CreateWalletCommand;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.model.wallet.WalletBalance;
import org.juno.core.domain.service.wallet.CreateWalletService;
import org.juno.core.domain.service.wallet.GetWalletBalanceService;
import org.juno.core.domain.service.wallet.GetWalletDetailsService;
import org.juno.core.infrastructure.web.common.ApiResponse;
import org.juno.core.infrastructure.web.dto.wallet.CreateWalletRequest;
import org.juno.core.infrastructure.web.dto.wallet.WalletBalanceResponse;
import org.juno.core.infrastructure.web.dto.wallet.WalletResponse;

import java.util.UUID;

/**
 * REST controller for wallet operations.
 *
 * <p>Depends on {@link CreateWalletService} by interface — never on the use case implementation directly.</p>
 */
@RestController
@RequestMapping("/api/v1/wallets")
public class WalletController {
	private final CreateWalletService createWalletService;
	private final GetWalletBalanceService getWalletBalanceService;
	private final GetWalletDetailsService getWalletDetailsService;

	public WalletController(CreateWalletService createWalletService, GetWalletBalanceService getWalletBalanceService, GetWalletDetailsService getWalletDetailsService) {
		this.createWalletService = createWalletService;
		this.getWalletBalanceService = getWalletBalanceService;
		this.getWalletDetailsService = getWalletDetailsService;
	}

	/**
	 * Creates a new wallet for the given owner.
	 */
	@PostMapping
	public ResponseEntity<ApiResponse<WalletResponse>> createWallet(@Valid @RequestBody CreateWalletRequest request) {
		CreateWalletCommand command = new CreateWalletCommand(
				request.getOwnerId(), request.getType(), request.getCurrency()
		);
		Wallet wallet = createWalletService.createWallet(command);
		WalletResponse responseDTO = WalletResponse.from(wallet);
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(HttpStatus.CREATED.value(), "Wallet created successfully", responseDTO));
	}

	/**
	 * Retrieves computed balance of a given owner.
	 */
	@GetMapping("/{id}/balance")
	public ResponseEntity<ApiResponse<WalletBalanceResponse>> getBalance(@PathVariable UUID id) {
		WalletBalance balance = getWalletBalanceService.getBalance(id);
		return ResponseEntity.ok(ApiResponse.success(200, "Balance retrieved successfully", WalletBalanceResponse.from(balance)));
	}

	/**
	 * Retrieves wallet details of an owner.
	 */
	@GetMapping("/{walletId}")
	public ResponseEntity<ApiResponse<WalletResponse>> getWallet(@PathVariable UUID walletId) {
		Wallet wallet = getWalletDetailsService.getDetails(walletId);
		return ResponseEntity.ok(ApiResponse.success(200, "Wallet details retrieved successfully", WalletResponse.from(wallet)));
	}
}
