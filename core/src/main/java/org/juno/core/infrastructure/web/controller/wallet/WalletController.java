/*
 * Juno Core: Digital Wallet and Payment Microservice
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
package org.juno.core.infrastructure.web.controller.wallet;

import jakarta.validation.Valid;
import java.util.UUID;
import org.juno.core.application.command.wallet.CreateWalletCommand;
import org.juno.core.application.port.in.wallet.CreateWalletUseCase;
import org.juno.core.application.port.in.wallet.GetWalletBalanceUseCase;
import org.juno.core.application.port.in.wallet.GetWalletUseCase;
import org.juno.core.application.result.wallet.WalletBalance;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.infrastructure.web.common.ApiResponse;
import org.juno.core.infrastructure.web.dto.wallet.request.CreateWalletRequest;
import org.juno.core.infrastructure.web.dto.wallet.response.WalletBalanceResponse;
import org.juno.core.infrastructure.web.dto.wallet.response.WalletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for wallet operations.
 *
 * <p>Depends on {@link CreateWalletUseCase} by interface — never on the use case implementation
 * directly.
 */
@RestController
@RequestMapping("/api/v1/wallets")
public class WalletController {
  private final CreateWalletUseCase createWalletUseCase;
  private final GetWalletBalanceUseCase getWalletBalanceUseCase;
  private final GetWalletUseCase getWalletUseCase;

  public WalletController(
      CreateWalletUseCase createWalletUseCase,
      GetWalletBalanceUseCase getWalletBalanceUseCase,
      GetWalletUseCase getWalletUseCase) {
    this.createWalletUseCase = createWalletUseCase;
    this.getWalletBalanceUseCase = getWalletBalanceUseCase;
    this.getWalletUseCase = getWalletUseCase;
  }

  /** Creates a new wallet for the given owner. */
  @PostMapping
  public ResponseEntity<ApiResponse<WalletResponse>> createWallet(
      @Valid @RequestBody CreateWalletRequest request) {
    CreateWalletCommand command =
        new CreateWalletCommand(request.getOwnerId(), request.getType(), request.getCurrency());
    Wallet wallet = createWalletUseCase.createWallet(command);
    WalletResponse responseDTO = WalletResponse.from(wallet);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(ApiResponse.ok(responseDTO, "Wallet created successfully"));
  }

  /** Retrieves computed balance of a given owner. */
  @GetMapping("/{id}/balance")
  public ResponseEntity<ApiResponse<WalletBalanceResponse>> getBalance(@PathVariable UUID id) {
    WalletBalance balance = getWalletBalanceUseCase.getBalance(id);
    return ResponseEntity.ok(
        ApiResponse.ok(WalletBalanceResponse.from(balance), "Balance retrieved successfully"));
  }

  /** Retrieves wallet details of an owner. */
  @GetMapping("/{walletId}")
  public ResponseEntity<ApiResponse<WalletResponse>> getWallet(@PathVariable UUID walletId) {
    Wallet wallet = getWalletUseCase.getDetails(walletId);
    return ResponseEntity.ok(
        ApiResponse.ok(WalletResponse.from(wallet), "Wallet details retrieved successfully"));
  }
}
