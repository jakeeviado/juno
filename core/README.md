## Core: Digital Wallet and Payment Microservice
Microservice responsible for wallet management, processes deposits, withdrawals, and transfers atomically across multiple payment gateways, and keeps an immutable, double-entry ledger as the single source of truth.

**Implemented in:**
* Java 21, Spring Boot 4.0.6
* PostgreSQL 16 (Flyway migrations)
* JUnit 5, Mockito
* Docker, Docker Compose
* Stripe & Paymongo Payment Gateway Integration

### Modules
The codebase is organized into five (5) modules.

| Modules                     | Scope                                                                                                                                                                                |
|:----------------------------|:-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Wallet Management**       | Manages wallet lifecycle (create/freeze/unfreeze/close) and exposes live balance and detail retrieval, derived from the ledger.                                                      |
| **Core Transactions**       | Executes deposits, withdrawals, and transfers with database-enforced idempotency.                                                                                                    |
| **Ledger**                  | Double-entry bookkeeping (debit/credit) with immutable, append-only constraints for all transactions and reversals.                                                                  |
| **Events**                  | Kafka-based publisher for post-commit system state transitions.                                                                                                                      |
| **Reliability & Integrity** | Abstracts payment gateways (Stripe & PayMongo with HMAC-SHA256 webhook verification), handles fee calculations, processes transaction reversals, and enforces system reconciliation. |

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

### Use Case Diagram

Displays the use cases available in the system and their relationships to each actor.

```mermaid
---
config:
  layout: dagre
---
flowchart LR
 subgraph subGraph0["Juno Core System"]
        UC_CreateWallet("Create / Close Wallet")
        UC_FreezeWallet("Freeze / Unfreeze Wallet")
        UC_GetBalance("View Live Balance & History")
        UC_Deposit("Initiate Deposit (Pay-In)")
        UC_Transfer("Transfer Funds (Wallet-to-Wallet)")
        UC_Withdraw("Initiate Withdrawal (Pay-Out)")
        UC_SettleDeposit("Process Payment Success Webhook")
        UC_SettleWithdraw("Confirm Payout Success Webhook")
        UC_ReverseTx("Execute Transaction Reversal")
  end
 subgraph s1["Governance"]
        SystemAdmin["System Admin"]
  end
    AccountHolder["Account Holder"] --> UC_CreateWallet & UC_GetBalance & UC_Deposit & UC_Transfer & UC_Withdraw
    UC_Deposit L_UC_Deposit_Gateway_0@-. Trigger Gateway .-> Gateway["Payment Gateway<br>(Stripe / PayMongo)"]
    Gateway L_Gateway_UC_SettleDeposit_0@-. Webhook Notification .-> UC_SettleDeposit & UC_SettleWithdraw
    UC_Withdraw L_UC_Withdraw_Gateway_0@-. Dispatch Payout .-> Gateway
    SystemAdmin --> UC_FreezeWallet & UC_ReverseTx

     UC_CreateWallet:::system
     UC_FreezeWallet:::system
     UC_GetBalance:::system
     UC_Deposit:::system
     UC_Transfer:::system
     UC_Withdraw:::system
     UC_SettleDeposit:::system
     UC_SettleWithdraw:::system
     UC_ReverseTx:::system
     SystemAdmin:::actor
     AccountHolder:::actor
     Gateway:::external
    classDef actor fill:#f9f9f9,stroke:#333,stroke-width:2px,color:#1f2937
    classDef system fill:#eef2ff,stroke:#6366f1,stroke-width:2px,color:#1f2937
    classDef external fill:#fff7ed,stroke:#f97316,stroke-width:2px,color:#1f2937

    L_UC_Deposit_Gateway_0@{ animation: slow } 
    L_Gateway_UC_SettleDeposit_0@{ animation: slow } 
    L_Gateway_UC_SettleWithdraw_0@{ animation: slow } 
    L_UC_Withdraw_Gateway_0@{ animation: slow }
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

**3. Reversals**

| Method | Endpoint                            | Description                                   |
|--------|-------------------------------------|-----------------------------------------------|
| POST   | `/api/v1/reversals/{transactionId}` | Reverse transaction via opposing ledger entry |

**4. Wallet Administration**

| Method | Endpoint                                    | Description                |
|--------|---------------------------------------------|----------------------------|
| POST   | `/api/v1/admin/wallets/{walletId}/freeze`   | Freeze an active wallet    |
| POST   | `/api/v1/admin/wallets/{walletId}/unfreeze` | Unfreeze a frozen wallet   |
| POST   | `/api/v1/admin/wallets/{walletId}/close`    | Permanently close a wallet |

**5. Webhook Receivers**

| Method | Endpoint                    | Header Required      | Description                       | 
|--------|-----------------------------|----------------------|-----------------------------------|
| POST   | `/api/v1/webhooks/stripe`   | `Stripe-Signature`   | Process inbound Stripe webhooks   |
| POST   | `/api/v1/webhooks/paymongo` | `Paymongo-Signature` | Process inbound PayMongo webhooks |

---
