/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.domain.entity.wallet;

import jakarta.persistence.*;
import java.util.Date;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletStatus;
import org.juno.core.domain.enums.wallet.WalletType;

/**
 * Represents a financial wallet owned by a user or entity.
 *
 * @see org.juno.core.domain.enums.wallet.WalletType
 * @see org.juno.core.domain.enums.wallet.WalletStatus
 */
@Entity
@Getter
@Setter
@Table(name = "wallets")
public class Wallet {
  @Id @GeneratedValue @UuidGenerator private UUID id;

  @Column(nullable = false)
  private UUID ownerId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private WalletType type;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Currency currency;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private WalletStatus status;

  private Date createdAt;

  private Date updatedAt;

  private Date deletedAt;
}
