package org.watchdogs.juno.infrastructure.web.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.watchdogs.juno.domain.entity.wallet.Wallet;
import org.watchdogs.juno.domain.service.wallet.CreateWalletService;
import org.watchdogs.juno.infrastructure.web.common.ApiResponse;
import org.watchdogs.juno.infrastructure.web.dto.wallet.CreateWalletRequestDTO;
import org.watchdogs.juno.infrastructure.web.dto.wallet.CreateWalletResponseDTO;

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

	public WalletController(CreateWalletService createWalletService) {
		this.createWalletService = createWalletService;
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
}
