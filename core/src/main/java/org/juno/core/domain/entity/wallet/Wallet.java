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
