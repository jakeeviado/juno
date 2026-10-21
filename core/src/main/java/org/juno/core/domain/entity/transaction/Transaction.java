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
package org.juno.core.domain.entity.transaction;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;

@Entity
@Getter
@Setter
@Builder
@Table(
    name = "transactions",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uq_transactions_idempotency_key",
            columnNames = "idempotency_key"))
@AllArgsConstructor
public class Transaction {

  @Id @GeneratedValue @UuidGenerator private UUID id;

  @Column(name = "idempotency_key", nullable = false, updatable = false, length = 64)
  private String idempotencyKey;

  @Column(name = "source_wallet_id", nullable = false)
  private UUID walletId;

  @Column(name = "destination_wallet_id")
  private UUID targetWalletId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private TransactionType type;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private TransactionStatus status;

  @Column(name = "gateway_reference")
  private String gatewayReference;

  @Column(name = "gateway_provider", length = 50)
  private String gatewayProvider;

  @Column(nullable = false, precision = 19, scale = 4)
  private BigDecimal amount;

  @Builder.Default
  @Column(name = "fee_amount", nullable = false, precision = 19, scale = 4)
  private BigDecimal feeAmount = BigDecimal.ZERO;

  @Column(nullable = false, length = 10)
  private String currency;

  @Column(name = "reversed_by")
  private UUID reversedBy;

  @Builder.Default
  @Column(nullable = false, updatable = false)
  private Instant createdAt = Instant.now();

  protected Transaction() {}

  /**
   * Transitions this transaction to {@link TransactionStatus#COMPLETED}. Called after all ledger
   * entries have been successfully written.
   */
  public void complete() {
    this.status = TransactionStatus.COMPLETED;
  }

  /** Transitions this transaction to {@link TransactionStatus#FAILED}. */
  public void failed() {
    this.status = TransactionStatus.FAILED;
  }

  public void reversed() {
    this.status = TransactionStatus.REVERSED;
  }

  /**
   * Transitions this transaction to {@link TransactionStatus#REVERSED}, recording the reversal
   * transaction that reversed it.
   */
  public void markReversed(UUID reversalTransactionId) {
    this.status = TransactionStatus.REVERSED;
    this.reversedBy = reversalTransactionId;
  }

  /**
   * Creates a new REVERSAL transaction mirroring {@code originalTransactionId}, with source and
   * destination wallets swapped.
   */
  public static Transaction createReversal(
      UUID sourceWalletId,
      UUID targetWalletId,
      BigDecimal amount,
      String currency,
      UUID originalTransactionId) {
    return Transaction.builder()
        .idempotencyKey("REVERSAL-" + originalTransactionId)
        .walletId(sourceWalletId)
        .targetWalletId(targetWalletId)
        .type(TransactionType.REVERSAL)
        .status(TransactionStatus.COMPLETED)
        .amount(amount)
        .currency(currency)
        .build();
  }
}
