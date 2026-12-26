/*
 * Juno: E-Wallet and Payments Processing Platform
 * Copyright (C) 2026 Jake Viado
 * Licensed under the GNU AGPLv3. Source: https://github.com/jakeeviado/juno
 */
package org.juno.core.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.juno.core.application.command.ledger.WriteLedgerEntriesCommand;
import org.juno.core.application.port.in.ledger.WriteLedgerEntriesUseCase;
import org.juno.core.application.port.out.event.PaymentEventPublisher;
import org.juno.core.domain.entity.transaction.Transaction;
import org.juno.core.domain.entity.wallet.Wallet;
import org.juno.core.domain.enums.transaction.TransactionStatus;
import org.juno.core.domain.enums.transaction.TransactionType;
import org.juno.core.domain.enums.wallet.Currency;
import org.juno.core.domain.enums.wallet.WalletStatus;
import org.juno.core.domain.enums.wallet.WalletType;
import org.juno.core.domain.port.repository.ledger.LedgerRepository;
import org.juno.core.domain.port.repository.transaction.TransactionRepository;
import org.juno.core.domain.port.repository.wallet.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Base class for tests that run the whole application against a real PostgreSQL.
 *
 * <p>Boots the real Spring context, runs the real Flyway migrations and lets Hibernate validate the
 * entities against the migrated schema, so nothing between the HTTP edge and the database is
 * mocked. Only the two things that need infrastructure this suite does not provide are replaced:
 * the Kafka publisher and the Kafka admin client.
 *
 * <p>All subclasses share one container and one application context. They must therefore leave the
 * database in a state other tests can live with: every test creates its own wallets and never
 * relies on, or removes, another test's rows. After each test the base class asserts that the
 * ledger as a whole still nets to zero.
 *
 * <p>Requires a running Docker daemon.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class PostgresIntegrationTest {

  protected static final UUID FEE_WALLET_ID =
      UUID.fromString("00000000-0000-0000-0000-000000000001");
  protected static final UUID STRIPE_FLOAT_WALLET_ID =
      UUID.fromString("11111111-1111-1111-1111-111111111111");
  protected static final UUID PAYMONGO_FLOAT_WALLET_ID =
      UUID.fromString("22222222-2222-2222-2222-222222222222");

  /** Flat fee charged on every transfer, so that tests exercise the fee path. */
  protected static final BigDecimal TRANSFER_FEE = new BigDecimal("5.00");

  protected static final String PAYMONGO_WEBHOOK_SECRET = "whsk_integration_test";

  // One container for the whole test JVM; Testcontainers' Ryuk container removes it on exit.
  private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18-alpine");

  static {
    POSTGRES.start();
  }

  @DynamicPropertySource
  static void configure(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
    registry.add("spring.datasource.username", POSTGRES::getUsername);
    registry.add("spring.datasource.password", POSTGRES::getPassword);
    // The concurrency tests run 20 transactions at once; give each one its own connection.
    registry.add("spring.datasource.hikari.maximum-pool-size", () -> "30");

    // application.yml requires these and has no defaults for the secrets.
    registry.add("paymongo.secret-key", () -> "sk_test_integration");
    registry.add("paymongo.webhook-secret", () -> PAYMONGO_WEBHOOK_SECRET);
    registry.add("stripe.secret-key", () -> "sk_test_integration");
    registry.add("stripe.webhook-secret", () -> "whsec_integration");

    registry.add("juno.fee-wallet-id", FEE_WALLET_ID::toString);
    registry.add("stripe.float-wallet-id", STRIPE_FLOAT_WALLET_ID::toString);
    registry.add("paymongo.float-wallet-id", PAYMONGO_FLOAT_WALLET_ID::toString);

    // Transfers have no gateway rule, so they fall through to the default rule.
    registry.add("fee-config.default-rule.flat-amount", TRANSFER_FEE::toPlainString);
  }

  @MockitoBean protected PaymentEventPublisher paymentEventPublisher;

  // Replaced so startup does not wait on a Kafka broker that is not there.
  @MockitoBean KafkaAdmin kafkaAdmin;

  @Autowired protected WalletRepository walletRepository;
  @Autowired protected TransactionRepository transactionRepository;
  @Autowired protected LedgerRepository ledgerRepository;
  @Autowired protected WriteLedgerEntriesUseCase writeLedgerEntriesUseCase;

  @Value("${local.server.port}")
  protected int port;

  protected JdbcTemplate jdbc;

  @Autowired
  void setDataSource(DataSource dataSource) {
    this.jdbc = new JdbcTemplate(dataSource);
  }

  /** The fee wallet and the gateway float wallets are referenced by foreign keys. */
  @BeforeEach
  void createSystemWallets() {
    for (UUID id : List.of(FEE_WALLET_ID, STRIPE_FLOAT_WALLET_ID, PAYMONGO_FLOAT_WALLET_ID)) {
      jdbc.update(
          "INSERT INTO wallets (id, owner_id, type, currency, status)"
              + " VALUES (?, ?, 'FLOAT', 'PHP', 'ACTIVE') ON CONFLICT (id) DO NOTHING",
          id,
          UUID.randomUUID());
    }
  }

  /**
   * Double entry means every entry has a counterpart: across the whole ledger, debits = credits.
   */
  @AfterEach
  void ledgerStillNetsToZero() {
    BigDecimal net =
        jdbc.queryForObject(
            "SELECT COALESCE(SUM(CASE type WHEN 'CREDIT' THEN amount ELSE -amount END), 0)"
                + " FROM ledger_entries",
            BigDecimal.class);
    assertThat(net).as("net of every ledger entry in the database").isEqualByComparingTo("0");
  }

  protected static String newKey() {
    return "it-" + UUID.randomUUID();
  }

  protected UUID createWallet() {
    return createWallet(WalletType.PERSONAL);
  }

  protected UUID createWallet(WalletType type) {
    Wallet wallet = new Wallet();
    Date now = new Date();
    wallet.setOwnerId(UUID.randomUUID());
    wallet.setType(type);
    wallet.setCurrency(Currency.PHP);
    wallet.setStatus(WalletStatus.ACTIVE);
    wallet.setCreatedAt(now);
    wallet.setUpdatedAt(now);
    return walletRepository.save(wallet).getId();
  }

  /**
   * Puts money in a wallet the way a settled deposit does: a completed DEPOSIT transaction and a
   * balanced debit/credit pair, with a fresh treasury wallet on the other side so the funds are not
   * conjured out of nothing.
   */
  protected void fund(UUID walletId, String amount) {
    BigDecimal value = new BigDecimal(amount);
    UUID treasury = createWallet(WalletType.FLOAT);
    Transaction deposit =
        transactionRepository.save(
            Transaction.builder()
                .idempotencyKey("fund-" + UUID.randomUUID())
                .walletId(walletId)
                .type(TransactionType.DEPOSIT)
                .status(TransactionStatus.COMPLETED)
                .amount(value)
                .currency("PHP")
                .build());
    writeLedgerEntriesUseCase.execute(
        new WriteLedgerEntriesCommand(
            deposit.getId(),
            treasury,
            walletId,
            value,
            "PHP",
            ledgerRepository.computeBalanceByWalletId(treasury),
            ledgerRepository.computeBalanceByWalletId(walletId)));
  }

  /** The wallet's balance as the database derives it: the sum of all its ledger entries. */
  protected BigDecimal balanceOf(UUID walletId) {
    return jdbc.queryForObject(
        "SELECT balance FROM wallet_balances WHERE wallet_id = ?", BigDecimal.class, walletId);
  }

  /** Credits minus debits over the entries of one transaction; zero when it is balanced. */
  protected BigDecimal netLedgerOf(UUID transactionId) {
    return jdbc.queryForObject(
        "SELECT COALESCE(SUM(CASE type WHEN 'CREDIT' THEN amount ELSE -amount END), 0)"
            + " FROM ledger_entries WHERE transaction_id = ?",
        BigDecimal.class,
        transactionId);
  }

  protected long ledgerEntryCount(UUID transactionId) {
    return jdbc.queryForObject(
        "SELECT COUNT(*) FROM ledger_entries WHERE transaction_id = ?", Long.class, transactionId);
  }

  /** What one concurrent call produced: its result, or the exception it threw. */
  protected record Outcome<T>(T value, Throwable error) {
    boolean succeeded() {
      return error == null;
    }
  }

  /**
   * Runs {@code task} on {@code count} threads and releases them all at once, so that they really
   * do overlap instead of running one after another. Never throws for a failing task; the failure
   * is reported in the returned outcome.
   */
  protected static <T> List<Outcome<T>> runConcurrently(int count, Callable<T> task)
      throws Exception {
    ExecutorService pool = Executors.newFixedThreadPool(count);
    try {
      CountDownLatch ready = new CountDownLatch(count);
      CountDownLatch go = new CountDownLatch(1);
      List<Future<Outcome<T>>> futures = new ArrayList<>();
      for (int i = 0; i < count; i++) {
        futures.add(
            pool.submit(
                () -> {
                  ready.countDown();
                  go.await();
                  try {
                    return new Outcome<T>(task.call(), null);
                  } catch (Throwable t) {
                    return new Outcome<T>(null, t);
                  }
                }));
      }
      assertThat(ready.await(30, TimeUnit.SECONDS)).as("all threads started").isTrue();
      go.countDown();

      List<Outcome<T>> outcomes = new ArrayList<>();
      for (Future<Outcome<T>> future : futures) {
        outcomes.add(future.get(60, TimeUnit.SECONDS));
      }
      return outcomes;
    } finally {
      pool.shutdownNow();
    }
  }
}
