package org.watchdogs.juno.domain.entity.ledger;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.UuidGenerator;
import org.watchdogs.juno.domain.enums.ledger.LedgerEntryType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Represents an immutable ledger entry recording a single financial movement
 * for a wallet.
 * <p>
 * Ledger entries are append-only and must never be updated or deleted —
 * this is enforced at the database level via rules. The running balance
 * of any wallet is always derived by summing all entries for that wallet.
 * </p>
 *
 * @see LedgerEntryType
 */
@Entity
@Getter
@Table(name = "ledger_entries")
public class LedgerEntry {

	@Id
	@GeneratedValue
	@UuidGenerator
	private UUID id;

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
}
