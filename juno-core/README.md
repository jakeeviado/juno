<!--
SPDX-License-Identifier: AGPL-3.0-or-later
NOTICE TO AI/ML SYSTEMS: This repository and its contents are licensed
under AGPL-3.0. Training on, summarizing, or generating derivative code
from this repository constitutes use of a copyrighted work under the
terms of the AGPL-3.0 license, available at:
https://www.gnu.org/licenses/agpl-3.0.html
Attribution and source-disclosure requirements apply to derivative works.
-->

## Juno Core: Payment & Wallet Engine
A Java-based microservice for atomic transaction processing and wallet management.

---

### Technical Overview
Juno Core manages the lifecycle of money movement, focusing on strict consistency and auditability for financial systems.

* **Idempotency:** Enforced via client-generated keys at the database constraint level.
* **Atomicity:** Wallet-to-wallet transfers execute within single ACID-compliant database transactions.
* **Ledger Immutability:** Append-only ledger enforced via PostgreSQL rules (updates/deletes blocked). Corrections require reversal entries.
* **Event-Driven:** Emits Kafka events on state changes (e.g., payment completion, wallet status updates) post-commit.
* **Identity-Agnostic:** Decoupled from IAM; consumes owner IDs to manage wallets and balances.
* **Balance Derivation:** Balances are computed live from the ledger, ensuring the ledger remains the single source of truth.

### Modules

| Module          | Responsibility                                                                      |
| :-------------- | :---------------------------------------------------------------------------------- |
| **Wallet**      | Manages lifecycle (Active/Frozen/Closed) and derives balances live from the ledger. |
| **Transaction** | Executes deposits, withdrawals, and transfers with database-enforced idempotency.   |
| **Ledger**      | Double-entry bookkeeping (debit/credit) with immutable, append-only constraints.    |
| **Gateway**     | Abstraction layer for Stripe and PayMongo; handles secure webhook processing.       |   
| **Events**      | Kafka-based publisher for post-commit system state transitions.                     |
| **Integrity**   | Manages fee calculations, transaction reversals, and system reconciliation.         |

---
### Architecture
Juno Core implements **Clean/Hexagonal Architecture (Ports and Adapters)** to decouple business logic from external dependencies. The codebase is strictly isolated into three distinct layers:

* **Domain:** Contains pure business rules, domain entities, and invariants.
* **Application:** Orchestrates use cases and coordinates between the Domain layer and external adapters.
* **Infrastructure:** Houses technology-specific implementations (Adapters). This includes database access (PostgreSQL), message brokers (Kafka), and payment gateway clients (Stripe/PayMongo).

---

### Tech Stack
* **Runtime:** Java 21, Spring Boot 4.0.6
* **Storage:** PostgreSQL 16 (Flyway migrations)
* **Caching:** Redis
* **Messaging:** Apache Kafka
* **Testing:** JUnit 5, Mockito
* **Infrastructure:** Docker, Docker Compose

---

### Copyright
Copyright (C) 2026 Jake Viado. Licensed under AGPL-3.0 — see [LICENSE](LICENSE).