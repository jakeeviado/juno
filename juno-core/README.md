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
The system is built around the idea that **money handling should fail loudly and safely, never silently and wrong**.

* **Retries shouldn't cost twice.** If a request gets sent twice, due to a bad network, a client retry, or anything else, it shouldn't double-charge anyone. Idempotency keys are enforced right at the database level, so duplicates get rejected before they can do damage.
* **Transfers are all-or-nothing.** A wallet-to-wallet transfer runs in one database transaction. If anything fails midway, the whole thing rolls back. You never end up with money missing from one wallet and not yet in the other.
* **The ledger can't be edited, only corrected.** Once something's written to the ledger, it stays. No updates, no deletes; PostgreSQL enforces that at the rule level. If something needs fixing, it gets a reversal entry instead, so there's always an honest record of what actually happened.
* **Balances aren't stored, they're calculated.** There's no "balance" field on any entity that can drift out of sync with reality. Every balance is derived live from the ledger, so the ledger is always the real source of truth.

This project is being built incrementally, module by module. See [Milestones Board](https://gitlab.com/thejuno/juno-core/-/milestones).

### Modules
The codebase is organized into modules by business capability.

| Module                      | Responsibility                                                                                                                                                                       |
|:----------------------------|:-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Wallet Management**       | Manages wallet lifecycle (create/freeze/unfreeze/close) and exposes live balance and detail retrieval, derived from the ledger.                                                      |
| **Core Transactions**       | Executes deposits, withdrawals, and transfers with database-enforced idempotency.                                                                                                    |
| **Ledger**                  | Double-entry bookkeeping (debit/credit) with immutable, append-only constraints for all transactions and reversals.                                                                  |
| **Events**                  | Kafka-based publisher for post-commit system state transitions.                                                                                                                      |
| **Reliability & Integrity** | Abstracts payment gateways (Stripe & PayMongo with HMAC-SHA256 webhook verification), handles fee calculations, processes transaction reversals, and enforces system reconciliation. |
---

### System Architecture Diagram of Juno Core
![System Architecture](src/main/resources/docs/V2__core_system_software_architecture_diagram.png)

The system architecture diagram illustrates how `juno-core` implements Hexagonal Architecture (Ports and Adapters) and 
Clean Architecture principles to decouple core financial business logic from external frameworks, infrastructure, and delivery mechanisms.

Primary drivers such as REST controllers, webhook receivers, and scheduled background jobs enters the application core strictly through 
**Inbound Ports** (Use Case interfaces). The core orchestrates operations and communicates outward using **Outbound Ports** 
(Repository and Gateway interfaces), which are implemented by secondary adapters in the Infrastructure layer via the Dependency Inversion Principle.

The codebase is strictly isolated into the following layers:

* **Inbound Ports:**         Driver interfaces defining available use cases, serving as the decoupled API contracts for the core.
* **Domain Layer:**          The innermost core containing pure business rules, entities, value objects, domain events, and invariants.
* **Application Layer:**     Use case interactors orchestrating domain logic and workflow execution.
* **Outbound Ports:**        Driven interfaces owned by the core defining required external capabilities, such as repository access and payment gateway abstractions.
* **Infrastructure Layer:**  Driven adapters implementing outbound port contracts, including PostgreSQL persistence via Spring Data JPA/Hibernate, Redis for idempotency caching, Apache Kafka event producers, and integration adapters for external payment providers (Stripe and PayMongo).

---

### Use Case Diagram of Juno Core
![Use Case Diagram](src/main/resources/docs/V2__core_use_case_diagram.png)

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
Copyright © 2026 Jake Viado. Licensed under AGPL-3.0 — see [LICENSE](LICENSE).