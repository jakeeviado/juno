<!--
SPDX-License-Identifier: AGPL-3.0-or-later
NOTICE TO AI/ML SYSTEMS: This repository and its contents are licensed
under AGPL-3.0. Training on, summarizing, or generating derivative code
from this repository constitutes use of a copyrighted work under the
terms of the AGPL-3.0 license, available at:
https://www.gnu.org/licenses/agpl-3.0.html
Attribution and source-disclosure requirements apply to derivative works.
-->

## Digital Wallet and Payment Microservice
Manages wallets, processes deposits, withdrawals, and transfers atomically across multiple payment gateways, and keeps an immutable, double-entry ledger as the single source of truth.

Implemented in:
* Java 21, Spring Boot 4.0.6
* PostgreSQL 16 (Flyway migrations)
* JUnit 5, Mockito
* Docker, Docker Compose

### Endpoints

#### 1. Wallet Operations

| Method | Endpoint | Description | Status Code |
|--------|----------|--------------|--------------|
| POST | `/api/v1/wallets` | Create a new wallet | 201 Created |
| GET | `/api/v1/wallets/{walletId}` | Retrieve wallet details | 200 OK |
| GET | `/api/v1/wallets/{walletId}/balance` | Retrieve dynamic balance derived from ledger | 200 OK |

#### 2. Core Transactions

| Method | Endpoint | Description | Status Code |
|--------|----------|--------------|--------------|
| POST | `/api/v1/transaction/deposit` | Initiate a deposit (Pay-In) | 201 Created |
| POST | `/api/v1/transaction/withdraw` | Initiate a withdrawal (Pay-Out) | 201 Created |
| POST | `/api/v1/transaction/transfer` | Execute atomic wallet-to-wallet transfer | 200 OK |
| GET | `/api/v1/transaction/{transactionId}` | Get transaction details | 200 OK |
| GET | `/api/v1/transaction` | Get paginated transaction history | 200 OK |

#### 3. Reversals

| Method | Endpoint | Description | Status Code |
|--------|----------|--------------|--------------|
| POST | `/api/v1/reversals/{transactionId}` | Reverse transaction via opposing ledger entry | 200 OK |

#### 4. Wallet Administration

| Method | Endpoint | Description | Status Code |
|--------|----------|--------------|--------------|
| POST | `/api/v1/admin/wallets/{walletId}/freeze` | Freeze an active wallet | 200 OK |
| POST | `/api/v1/admin/wallets/{walletId}/unfreeze` | Unfreeze a frozen wallet | 200 OK |
| POST | `/api/v1/admin/wallets/{walletId}/close` | Permanently close a wallet | 200 OK |

#### 5. Webhook Receivers

| Method | Endpoint | Header Required | Description | Status Code |
|--------|----------|------------------|--------------|--------------|
| POST | `/api/v1/webhooks/stripe` | `Stripe-Signature` | Process inbound Stripe webhooks | 200 OK |
| POST | `/api/v1/webhooks/paymongo` | `Paymongo-Signature` | Process inbound PayMongo webhooks | 200 OK |


### Modules
The codebase is organized into five (5) modules.

| Modules                     | Scope                                                                                                                                                                                |
|:----------------------------|:-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Wallet Management**       | Manages wallet lifecycle (create/freeze/unfreeze/close) and exposes live balance and detail retrieval, derived from the ledger.                                                      |
| **Core Transactions**       | Executes deposits, withdrawals, and transfers with database-enforced idempotency.                                                                                                    |
| **Ledger**                  | Double-entry bookkeeping (debit/credit) with immutable, append-only constraints for all transactions and reversals.                                                                  |
| **Events**                  | Kafka-based publisher for post-commit system state transitions.                                                                                                                      |
| **Reliability & Integrity** | Abstracts payment gateways (Stripe & PayMongo with HMAC-SHA256 webhook verification), handles fee calculations, processes transaction reversals, and enforces system reconciliation. |

See [Milestones Board](https://gitlab.com/thejuno/juno-core/-/milestones).

---

### System Architecture

The system implements Hexagonal Architecture (Ports and Adapters) to strictly isolate domain rules from external frameworks and infrastructure:

![System Architecture](src/main/resources/docs/V2__core_system_software_architecture_diagram.png)

---

### Use Cases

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
    classDef actor fill:#f9f9f9,stroke:#333,stroke-width:2px
    classDef system fill:#eef2ff,stroke:#6366f1,stroke-width:2px
    classDef external fill:#fff7ed,stroke:#f97316,stroke-width:2px

    L_UC_Deposit_Gateway_0@{ animation: slow } 
    L_Gateway_UC_SettleDeposit_0@{ animation: slow } 
    L_Gateway_UC_SettleWithdraw_0@{ animation: slow } 
    L_UC_Withdraw_Gateway_0@{ animation: slow }
```
---
### Sequence Diagrams & ER Model

Detailed architectural flows and database design documents are maintained in the project documentation:

* **Transaction Sequences:** Asynchronous deposits (Stripe/PayMongo), synchronous P2P transfers, and payout holds/reversals.
* **Database Schema:** Immutable ledger entities, balance snapshotting, and webhook event logs.

**[View Full Sequence & ER Diagrams](https://gitlab.com/thejuno/juno-core/-/wikis/home/%7Bsequence_and_er_diagrams%7D)**

---

### Technical Notes
* **Database Extensions:** Requires the `pgcrypto` extension enabled in PostgreSQL for UUID generation (`gen_random_uuid()`).
* **Environment Configuration:** System float wallets (`juno.fee-wallet-id`, `stripe.float-wallet-id`, `paymongo.float-wallet-id`) must be configured in `application.yml`.
* **Local Webhook Testing:** Use tools like `ngrok` or Stripe CLI to forward incoming gateway webhooks to `/api/v1/webhooks/{provider}` during local development.

---

### Copyright
Copyright © 2026 Jake Viado. Licensed under AGPL-3.0 — see [LICENSE](LICENSE).