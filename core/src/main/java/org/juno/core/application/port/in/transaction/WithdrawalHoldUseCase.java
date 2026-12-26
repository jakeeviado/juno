/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.application.port.in.transaction;

import java.math.BigDecimal;
import java.util.UUID;
import org.juno.core.application.command.transaction.WithdrawCommand;
import org.juno.core.application.result.transaction.WithdrawalReservation;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.enums.gateway.PaymentGatewayProvider;

/**
 * The database half of a withdrawal: reserving, settling and releasing the funds behind it.
 *
 * <p>A hold is a real double-entry movement from the withdrawing wallet into the withdrawal hold
 * wallet (an escrow wallet). Because a wallet's balance is derived from the ledger, the reserved
 * amount leaves the available balance immediately, for every operation that checks funds, with no
 * separate "available vs held" bookkeeping.
 *
 * <pre>
 *   reserve   wallet --(amount + fee)--&gt; hold          PENDING
 *   settle    hold   --(amount)---------&gt; float        COMPLETED   (payout confirmed)
 *             hold   --(fee)------------&gt; fee wallet
 *   release   hold   --(amount + fee)--&gt; wallet        FAILED      (payout failed or was rejected)
 * </pre>
 *
 * <p>Every method runs in its own short database transaction. {@code WithdrawUseCase} calls them
 * one after the other with the gateway call in between, so no database transaction or row lock is
 * held while waiting on the network.
 */
public interface WithdrawalHoldUseCase {

  /**
   * Validates the request, then records a PENDING withdrawal and moves {@code amount + fee} from
   * the wallet into the hold wallet, atomically.
   *
   * <p>A retry of an already-recorded request returns the original withdrawal flagged as replayed.
   *
   * @throws org.juno.core.domain.exception.transaction.InsufficientFundsException if the wallet's
   *     available balance, which already excludes other pending withdrawals, cannot cover {@code
   *     amount + fee}
   * @throws org.juno.core.domain.exception.transaction.IdempotencyConflictException if the key was
   *     used by a different request
   */
  WithdrawalReservation reserve(
      WithdrawCommand command, PaymentGatewayProvider provider, BigDecimal fee);

  /** Records the gateway's reference on a reserved withdrawal so webhooks can find it. */
  Transaction attachGatewayReference(UUID transactionId, String gatewayReference);

  /**
   * Gives a reserved withdrawal's funds back to the wallet and marks it FAILED. Does nothing if the
   * withdrawal is no longer PENDING, so retries and duplicate notifications are safe.
   */
  void release(UUID transactionId);

  /**
   * Completes a reserved withdrawal after the payout is confirmed: pays the principal out of the
   * hold wallet to the gateway's float wallet and the fee to the fee wallet. Does nothing if the
   * withdrawal is no longer PENDING, so duplicate notifications never pay out twice.
   */
  void settle(UUID transactionId, UUID floatWalletId, UUID feeWalletId);
}
