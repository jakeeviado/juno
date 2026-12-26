/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.port.in.transaction;

import org.juno.core.application.command.transaction.DepositCommand;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.exception.transaction.IdempotencyConflictException;

/**
 * Input port interface for depositing funds into a wallet.
 *
 * <p>Deposits start as {@code PENDING} until confirmed via gateway webhook. Every request requires
 * a unique idempotency key to prevent duplicate processing.
 */
public interface DepositUseCase {

  /**
   * Initiates a deposit transaction.
   *
   * @param depositCommand deposit command payload.
   * @return newly created {@link Transaction} in {@code PENDING} status.
   * @throws IdempotencyConflictException if the idempotency key was already used for a different
   *     request. A retry of the same request returns the original transaction instead.
   */
  Transaction deposit(DepositCommand depositCommand);
}
