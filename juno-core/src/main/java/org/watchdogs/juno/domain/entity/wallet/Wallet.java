package org.watchdogs.juno.domain.entity.wallet;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;
import org.watchdogs.juno.domain.enums.wallet.Currency;
import org.watchdogs.juno.domain.enums.wallet.WalletStatus;
import org.watchdogs.juno.domain.enums.wallet.WalletType;

import java.util.Date;
import java.util.UUID;

/**
 * Represents a financial wallet owned by a user or entity.
 *
 * @see org.watchdogs.juno.domain.enums.wallet.WalletType
 * @see org.watchdogs.juno.domain.enums.wallet.WalletStatus
 */
@Entity
@Getter
@Setter
@Table(name = "wallets")
public class Wallet {
	@Id
	@GeneratedValue
	@UuidGenerator
	private UUID id;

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
