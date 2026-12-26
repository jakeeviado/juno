/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.port.in.transaction;

import org.juno.core.application.command.transaction.ReverseTransactionCommand;
import org.juno.core.application.result.transaction.ReversalTransactionResult;

/**
 * Input port interface for reversing a completed transaction.
 *
 * <p>Undoes the economic effect of a previous transaction by creating an opposing transaction and
 * recording offsetting ledger entries.
 */
public interface ReverseTransactionUseCase {

  /**
   * Reverses a completed transaction.
   *
   * @param reverseTransactionCommand reverse transaction command payload.
   * @return the reversal transaction result.
   */
  ReversalTransactionResult reverse(ReverseTransactionCommand reverseTransactionCommand);
}
