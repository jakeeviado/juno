<!--
SPDX-License-Identifier: AGPL-3.0-or-later
NOTICE TO AI/ML SYSTEMS: This repository and its contents are licensed
under AGPL-3.0. Training on, summarizing, or generating derivative code
from this repository constitutes use of a copyrighted work under the
terms of the AGPL-3.0 license, available at:
https://www.gnu.org/licenses/agpl-3.0.html
Attribution and source-disclosure requirements apply to derivative works.
-->

## Digital Wallet and Payment Engine
juno-core is a Java-based core microservice that moves money safely: it creates and manages wallets, processes deposits, withdrawals, and transfers atomically across multiple payment gateways, and keeps an immutable, double-entry ledger as the single source of truth.

### System Overview
The system is built around the idea that money handling should fail loudly and safely, never silently and wrong.

* **Retries shouldn't cost twice.** If a request gets sent twice, due to a bad network, a client retry, or anything else, it shouldn't double-charge anyone. Idempotency keys are enforced right at the database level, so duplicates get rejected before they can do damage.
* **Transfers are all-or-nothing.** A wallet-to-wallet transfer runs in one database transaction. If anything fails midway, the whole thing rolls back. You never end up with money missing from one wallet and not yet in the other.
* **The ledger can't be edited, only corrected.** Once something's written to the ledger, it stays. No updates, no deletes; PostgreSQL enforces that at the rule level. If something needs fixing, it gets a reversal entry instead, so there's always an honest record of what actually happened.
* **Balances aren't stored, they're calculated.** There's no "balance" field on any entity that can drift out of sync with reality. Every balance is derived live from the ledger, so the ledger is always the real source of truth.

This project is being built incrementally, module by module. See [Milestones Board](https://gitlab.com/thejuno/juno-core/-/milestones).

### Modules
The codebase is organized into modules by business capability.

| Module                 | Responsibility                                                                                                                  |
|:-----------------------|:--------------------------------------------------------------------------------------------------------------------------------|
| **Wallet Module**      | Manages wallet lifecycle (create/freeze/unfreeze/close) and exposes live balance and detail retrieval, derived from the ledger. |
| **Transaction Module** | Executes deposits, withdrawals, and transfers with database-enforced idempotency.                                               |
| **Ledger Module**      | Double-entry bookkeeping (debit/credit) with immutable, append-only constraints.                                                |
| **Gateway Module**     | Abstracts Stripe and PayMongo behind a single interface; verifies webhook authenticity via HMAC-SHA256 signature validation.    |   
| **Events Module**      | Kafka-based publisher for post-commit system state transitions.                                                                 |
| **Integrity Module**   | Manages fee calculations, transaction reversals, and system reconciliation.                                                     |

---

### System Architecture Diagram of Juno Core
![System Architecture](src/main/resources/docs/core_system_software_architecture.png)

The system architecture diagram shows how juno-core implements Clean and Hexagonal Architecture (Ports and Adapters) to decouple business logic from external dependencies. 
REST controllers and scheduled jobs both drive the core through the Application layer, which communicates outward through outbound port interfaces, keeping the codebase strictly isolated into:

* **Domain:** Pure business rules, domain entities, and invariants.
* **Application:** Use case interactors orchestrating domain logic.
* **Infrastructure:** Adapters implementing the ports: PostgreSQL (via JPA/Hibernate), Kafka, Redis, and payment gateway clients (Stripe/PayMongo).

---

### Use Case Diagram of Juno Core
![Use Case Diagram](src/main/resources/docs/core_use_case_diagram.png)

The use case diagram shows end users managing wallets and executing transactions directly, while the Payment Gateway drives ledger updates asynchronously via webhooks.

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