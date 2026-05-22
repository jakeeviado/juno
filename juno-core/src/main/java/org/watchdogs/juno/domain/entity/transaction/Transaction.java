package org.watchdogs.juno.domain.entity.transaction;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.hibernate.annotations.UuidGenerator;
import org.watchdogs.juno.domain.enums.transaction.TransactionStatus;
import org.watchdogs.juno.domain.enums.transaction.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Builder
@Table(
	   name = "transactions",
	   uniqueConstraints = @UniqueConstraint(
			 name = "uq_transactions_idempotency_key",
			 columnNames = "idempotency_key"
	   )
)
@AllArgsConstructor
public class Transaction {

	@Id
	@GeneratedValue
	@UuidGenerator
	private UUID id;

	@Column(name = "idempotency_key", nullable = false, updatable = false, length = 64)
	private String idempotencyKey;

	@Column(nullable = false)
	private UUID walletId;

	@Column
	private UUID targetWalletId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TransactionType type;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TransactionStatus status;

	@Column
	private String gatewayReference;

	@Column(nullable = false, precision = 19, scale = 4)
	private BigDecimal amount;

	@Column(nullable = false, length = 10)
	private String currency;

	@Builder.Default
	@Column(nullable = false, updatable = false)
	private Instant createdAt = Instant.now();

	protected Transaction() {}

	/**
	 * Transitions this transaction to {@link TransactionStatus#COMPLETED}.
	 * Called after all ledger entries have been successfully written.
	 * */
	public void complete() {
		this.status = TransactionStatus.COMPLETED;
	}
}