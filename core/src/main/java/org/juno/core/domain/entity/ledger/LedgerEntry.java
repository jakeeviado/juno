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
package org.juno.core.domain.entity.ledger;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import org.hibernate.annotations.UuidGenerator;
import org.juno.core.domain.enums.ledger.LedgerEntryType;

/**
 * Represents an immutable ledger entry recording a single financial movement for a wallet.
 *
 * <p>Ledger entries are append-only and must never be updated or deleted — this is enforced at the
 * database level via rules. The running balance of any wallet is always derived by summing all
 * entries for that wallet.
 *
 * @see LedgerEntryType
 */
@Entity
@Getter
@Table(name = "ledger_entries")
public class LedgerEntry {

  @Id @GeneratedValue @UuidGenerator private UUID id;

  @Column(nullable = false)
  private UUID transactionId;

  @Column(nullable = false)
  private UUID walletId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private LedgerEntryType type;

  @Column(nullable = false, precision = 19, scale = 4)
  private BigDecimal amount;

  @Column(nullable = false, length = 10)
  private String currency;

  @Column(nullable = false, precision = 19, scale = 4)
  private BigDecimal balanceBefore;

  @Column(nullable = false, precision = 19, scale = 4)
  private BigDecimal balanceAfter;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  protected LedgerEntry() {}

  private LedgerEntry(Builder builder) {
    this.transactionId = builder.transactionId;
    this.walletId = builder.walletId;
    this.type = builder.type;
    this.amount = builder.amount;
    this.currency = builder.currency;
    this.balanceBefore = builder.balanceBefore;
    this.balanceAfter = builder.balanceAfter;
    this.createdAt = Instant.now();
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private UUID transactionId;
    private UUID walletId;
    private LedgerEntryType type;
    private BigDecimal amount;
    private String currency;
    private BigDecimal balanceBefore;
    private BigDecimal balanceAfter;

    public Builder transactionId(UUID v) {
      this.transactionId = v;
      return this;
    }

    public Builder walletId(UUID v) {
      this.walletId = v;
      return this;
    }

    public Builder type(LedgerEntryType v) {
      this.type = v;
      return this;
    }

    public Builder amount(BigDecimal v) {
      this.amount = v;
      return this;
    }

    public Builder currency(String v) {
      this.currency = v;
      return this;
    }

    public Builder balanceBefore(BigDecimal v) {
      this.balanceBefore = v;
      return this;
    }

    public Builder balanceAfter(BigDecimal v) {
      this.balanceAfter = v;
      return this;
    }

    public LedgerEntry build() {
      return new LedgerEntry(this);
    }
  }
}
