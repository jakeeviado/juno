### Core: Digital Wallet and Payment Microservice

Manages wallets and moves money between them: deposits, withdrawals and transfers across Stripe and PayMongo. An append-only, double-entry ledger is the single source of truth, and every balance is derived from it.

**Built with** 

Java 21, Spring Boot 4, PostgreSQL 18 (Flyway migrations), Kafka, JUnit, Mockito, Testcontainers, ArchUnit.

### Modules

| Module                      | What it does                                                                                                                                  |
|:----------------------------|:----------------------------------------------------------------------------------------------------------------------------------------------|
| **Wallets**                 | Creates wallets and serves their details and live balance, computed from the ledger.                                                          |
| **Transactions**            | Deposits, withdrawals and transfers, with database-enforced idempotency and row locking.                                                      |
| **Ledger**                  | Double-entry debit/credit entries. Database rules make them append-only.                                                                      |
| **Payments**                | Stripe and PayMongo behind one gateway port, HMAC-verified webhooks, and the settlement that turns a confirmed payment into ledger entries.    |
| **Fees**                    | Picks a fee rule per gateway, payment method and transaction type. See the [fee engine guide](src/main/resources/docs/modules/fee-engine.md). |
| **Events**                  | Publishes `PaymentCompleted` to Kafka after the transaction commits, so consumers never hear about rolled-back work.                          |

Also built but not exposed over HTTP yet: transaction reversal (`ReverseTransactionService`). Wallet freeze, unfreeze and close are planned.

---

### Architecture

```
infrastructure -> application -> domain
```

Dependencies only point inward. The application layer reaches the outside world through ports (`PaymentEventPublisher`, `FeeRuleProvider`, `PaymentGatewayClient`, repositories), and infrastructure supplies the adapters. `ArchitectureTest` fails the build if that rule is broken.

One honest caveat: domain entities carry JPA and Lombok annotations. The test checks layer dependencies, not framework annotations on entities.

---

### Withdrawals reserve funds

A withdrawal does not wait for the payout to move money out of the wallet. When it is created, `amount + fee` is moved from the wallet into an escrow **hold wallet** with an ordinary double-entry ledger movement, so the wallet's balance drops immediately and a second withdrawal (or a transfer) cannot spend the same funds. Because balances are derived from the ledger, no separate "available vs held" bookkeeping exists.

| Step | Ledger movement | Withdrawal status |
|------|-----------------|-------------------|
| Created | wallet → hold (`amount + fee`) | `PENDING` |
| Payout confirmed (webhook) | hold → gateway float (`amount`), hold → fee wallet (`fee`) | `COMPLETED` |
| Payout failed or rejected | hold → wallet (`amount + fee`) | `FAILED` |

The gateway call runs between two short database transactions, so no connection or row lock is held while waiting on the network (see `WithdrawService` and `WithdrawalHoldService`). The hold wallet id is `juno.withdrawal-hold-wallet-id` (created by migration `V2`).

---

### Use Cases

```mermaid
flowchart LR
 subgraph core["Core"]
        UC_CreateWallet("Create Wallet")
        UC_GetBalance("View Balance & History")
        UC_Deposit("Initiate Deposit")
        UC_Transfer("Transfer Funds")
        UC_Withdraw("Initiate Withdrawal")
        UC_SettleDeposit("Settle Payment (webhook)")
        UC_SettleWithdraw("Settle Payout (webhook)")
        UC_FreezeWallet("Freeze / Close Wallet")
        UC_ReverseTx("Reverse Transaction")
 end
    AccountHolder["Account Holder"] --> UC_CreateWallet & UC_GetBalance & UC_Deposit & UC_Transfer & UC_Withdraw
    UC_Deposit -. trigger .-> Gateway["Payment Gateway<br>Stripe / PayMongo"]
    UC_Withdraw -. payout .-> Gateway
    Gateway -. webhook .-> UC_SettleDeposit & UC_SettleWithdraw
    SystemAdmin["System Admin"] --> UC_FreezeWallet & UC_ReverseTx

    classDef actor fill:#f9f9f9,stroke:#333,stroke-width:2px,color:#1f2937
    classDef system fill:#eef2ff,stroke:#6366f1,stroke-width:2px,color:#1f2937
    classDef planned fill:#f9f9f9,stroke:#999,stroke-width:2px,stroke-dasharray:5 5,color:#6b7280
    classDef external fill:#fff7ed,stroke:#f97316,stroke-width:2px,color:#1f2937
    class UC_CreateWallet,UC_GetBalance,UC_Deposit,UC_Transfer,UC_Withdraw,UC_SettleDeposit,UC_SettleWithdraw system
    class UC_FreezeWallet,UC_ReverseTx planned
    class AccountHolder,SystemAdmin actor
    class Gateway external
```

---

### Endpoints
**1. Wallet Management**

| Method | Endpoint                             | Description                                  |
|--------|--------------------------------------|----------------------------------------------|
| POST   | `/api/v1/wallets`                    | Create a new wallet                          |
| GET    | `/api/v1/wallets/{walletId}`         | Retrieve wallet details                      |
| GET    | `/api/v1/wallets/{walletId}/balance` | Retrieve dynamic balance derived from ledger |

**2. Core Transactions**

| Method | Endpoint                              | Description                              |
|--------|---------------------------------------|------------------------------------------|
| POST   | `/api/v1/transaction/deposit`         | Initiate a deposit (Pay-In)              |
| POST   | `/api/v1/transaction/withdraw`        | Initiate a withdrawal (Pay-Out)          |
| POST   | `/api/v1/transaction/transfer`        | Execute atomic wallet-to-wallet transfer |
| GET    | `/api/v1/transaction/{transactionId}` | Get transaction details                  |
| GET    | `/api/v1/transaction`                 | Get paginated transaction history        |

**3. Webhook receivers**

| Method | Endpoint                    | Header required      | Description                       |
|--------|-----------------------------|----------------------|-----------------------------------|
| POST   | `/api/v1/webhooks/stripe`   | `Stripe-Signature`   | Process inbound Stripe webhooks   |
| POST   | `/api/v1/webhooks/paymongo` | `Paymongo-Signature` | Process inbound PayMongo webhooks |

**Planned** (the gateway already routes these paths, but core does not serve them yet): `POST /api/v1/reversals/{transactionId}` and `POST /api/v1/admin/wallets/{walletId}/{freeze|unfreeze|close}`.

---

### Testing

```bash
./gradlew :core:test
```

Docker must be running: the integration tests start a PostgreSQL container with Testcontainers and run the real Flyway migrations against it. They are the reason the locking and idempotency claims are trustworthy, since mocks can't prove them.

| Test                                  | Proves                                                                                |
|---------------------------------------|---------------------------------------------------------------------------------------|
| `TransferLedgerIntegrationTest`       | A transfer with a fee moves the right amounts and the ledger sums to zero.            |
| `TransferConcurrencyIntegrationTest`  | 20 simultaneous transfers from one wallet never overdraw it.                          |
| `WebhookIdempotencyIntegrationTest`   | A duplicate webhook, delivered over HTTP or concurrently, credits the wallet once.    |
| `IdempotencyIntegrationTest`          | A reused idempotency key returns the original result and moves money once.            |
| `SchemaIntegrationTest`               | Hibernate validates the schema, and ledger entries can't be updated or deleted.       |
| `ArchitectureTest`                    | The domain and application layers don't depend on infrastructure.                     |
