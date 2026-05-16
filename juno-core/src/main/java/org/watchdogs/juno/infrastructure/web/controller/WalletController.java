package org.watchdogs.juno.infrastructure.web.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.watchdogs.juno.domain.entity.wallet.Wallet;
import org.watchdogs.juno.domain.model.wallet.WalletBalance;
import org.watchdogs.juno.domain.service.wallet.CreateWalletService;
import org.watchdogs.juno.domain.service.wallet.GetWalletBalanceService;
import org.watchdogs.juno.domain.service.wallet.GetWalletDetailsService;
import org.watchdogs.juno.infrastructure.web.common.ApiResponse;
import org.watchdogs.juno.infrastructure.web.dto.wallet.CreateWalletRequestDTO;
import org.watchdogs.juno.infrastructure.web.dto.wallet.CreateWalletResponseDTO;
import org.watchdogs.juno.infrastructure.web.dto.wallet.GetWalletBalanceResponseDTO;
import org.watchdogs.juno.infrastructure.web.dto.wallet.WalletResponseDTO;

import java.util.UUID;

/**
 * REST controller for wallet operations.
 *
 * <p>Base path: {@code /api/v1/wallets}</p>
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
	public ResponseEntity<ApiResponse<CreateWalletResponseDTO>> createWallet(@Valid @RequestBody CreateWalletRequestDTO request) {
		Wallet wallet = createWalletService.createWallet(request);
		CreateWalletResponseDTO responseDTO = CreateWalletResponseDTO.from(wallet);
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(HttpStatus.CREATED.value(), "Wallet created successfully", responseDTO));
	}

	/**
	 * Retrieves computed balance of a given owner.
	 */
	@GetMapping("/{id}/balance")
	public ResponseEntity<ApiResponse<GetWalletBalanceResponseDTO>> getBalance(@PathVariable UUID id) {
		WalletBalance balance = getWalletBalanceService.getBalance(id);
		return ResponseEntity.ok(ApiResponse.success(200, "Balance retrieved successfully", GetWalletBalanceResponseDTO.from(balance)));
	}

	/**
	 * Retrieves wallet details of an owner.
	 */
	@GetMapping("/{walletId}")
	public ResponseEntity<ApiResponse<WalletResponseDTO>> getWallet(@PathVariable UUID walletId) {
		Wallet wallet = getWalletDetailsService.getDetails(walletId);
		return ResponseEntity.ok(ApiResponse.success(200, "Wallet details retrieved successfully", WalletResponseDTO.from(wallet)));
	}
}
