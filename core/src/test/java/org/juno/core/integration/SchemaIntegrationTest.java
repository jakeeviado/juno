/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.juno.core.domain.entity.ledger.LedgerEntry;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.entity.webhook.PaymentGatewayWebhook;
import org.juno.core.domain.enums.ledger.LedgerEntryType;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.port.repository.webhook.WebhookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * Checks that the Flyway migrations and the JPA entities describe the same database.
 *
 * <p>The application context only starts if Hibernate's schema validation passes, so every test in
 * this class already proves that the entities match the migrated schema. The tests below make that
 * explicit, guard against validation being switched off, and write and read every entity to catch
 * the mismatches validation cannot see (nullability, defaults, JSON columns).
 */
class SchemaIntegrationTest extends PostgresIntegrationTest {

  @Autowired Environment environment;
  @Autowired WebhookRepository webhookRepository;

  @Test
  void flywayAppliedEveryMigrationSuccessfully() {
    Long failed =
        jdbc.queryForObject(
            "SELECT COUNT(*) FROM flyway_schema_history WHERE success = FALSE", Long.class);
    Long applied =
        jdbc.queryForObject(
            "SELECT COUNT(*) FROM flyway_schema_history WHERE version IS NOT NULL", Long.class);

    assertThat(failed).isZero();
    assertThat(applied).isPositive();
  }

  @Test
  void hibernateValidatesTheEntitiesInsteadOfCreatingTheSchema() {
    // If this were "update" or "create", Hibernate would quietly fix any drift between the
    // entities and the migrations and this suite could no longer detect it.
    assertThat(environment.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("validate");
  }

  @Test
  void everyEntityCanBeWrittenAndReadBack() {
    UUID walletId = createWallet();

    Transaction transaction =
        transactionRepository.save(
            Transaction.builder()
                .idempotencyKey(newKey())
                .walletId(walletId)
                .type(TransactionType.DEPOSIT)
                .status(TransactionStatus.INITIATED)
                .amount(new BigDecimal("123.4500"))
                .currency("PHP")
                .gatewayReference("pi_" + UUID.randomUUID())
                .gatewayProvider("stripe")
                .build());
    Transaction reloaded = transactionRepository.findById(transaction.getId()).orElseThrow();
    assertThat(reloaded.getAmount()).isEqualByComparingTo("123.45");
    assertThat(reloaded.getFeeAmount()).isEqualByComparingTo("0");
    assertThat(reloaded.getTargetWalletId()).isNull();
    assertThat(reloaded.getStatus()).isEqualTo(TransactionStatus.INITIATED);

    UUID treasuryId = createWallet();
    LedgerEntry credit =
        ledgerRepository.save(ledgerEntry(transaction, walletId, LedgerEntryType.CREDIT));
    // the matching debit keeps the shared ledger balanced
    ledgerRepository.save(ledgerEntry(transaction, treasuryId, LedgerEntryType.DEBIT));
    assertThat(credit.getId()).isNotNull();
    assertThat(balanceOf(walletId)).isEqualByComparingTo("123.45");
    assertThat(balanceOf(treasuryId)).isEqualByComparingTo("-123.45");

    PaymentGatewayWebhook webhook =
        webhookRepository.save(
            PaymentGatewayWebhook.builder()
                .provider("stripe")
                .eventType("payment_intent.succeeded")
                .eventId("evt_" + UUID.randomUUID())
                .payload("{\"amount\": 12345}")
                .build());
    PaymentGatewayWebhook storedWebhook = webhookRepository.findById(webhook.getId()).orElseThrow();
    assertThat(storedWebhook.isProcessed()).isFalse();
    assertThat(
            jdbc.queryForObject(
                "SELECT payload->>'amount' FROM payment_gateway_webhooks WHERE id = ?",
                String.class,
                webhook.getId()))
        .isEqualTo("12345");
  }

  @Test
  void theDatabaseRejectsAReusedIdempotencyKey() {
    UUID walletId = createWallet();
    String key = newKey();
    transactionRepository.save(depositWithKey(walletId, key));

    assertThatThrownBy(() -> transactionRepository.save(depositWithKey(walletId, key)))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void ledgerEntriesCannotBeUpdatedOrDeleted() {
    UUID walletId = createWallet();
    fund(walletId, "10.00");
    UUID entryId =
        jdbc.queryForObject(
            "SELECT id FROM ledger_entries WHERE wallet_id = ?", UUID.class, walletId);

    int updated =
        jdbc.update("UPDATE ledger_entries SET amount = amount + 1 WHERE id = ?", entryId);
    int deleted = jdbc.update("DELETE FROM ledger_entries WHERE id = ?", entryId);

    assertThat(updated).isZero();
    assertThat(deleted).isZero();
    assertThat(balanceOf(walletId)).isEqualByComparingTo("10.00");
  }

  private static LedgerEntry ledgerEntry(
      Transaction transaction, UUID walletId, LedgerEntryType type) {
    BigDecimal amount = new BigDecimal("123.45");
    return LedgerEntry.builder()
        .transactionId(transaction.getId())
        .walletId(walletId)
        .type(type)
        .amount(amount)
        .currency("PHP")
        .balanceBefore(BigDecimal.ZERO)
        .balanceAfter(type == LedgerEntryType.CREDIT ? amount : amount.negate())
        .build();
  }

  private static Transaction depositWithKey(UUID walletId, String key) {
    return Transaction.builder()
        .idempotencyKey(key)
        .walletId(walletId)
        .type(TransactionType.DEPOSIT)
        .status(TransactionStatus.INITIATED)
        .amount(new BigDecimal("1.00"))
        .currency("PHP")
        .build();
  }
}
