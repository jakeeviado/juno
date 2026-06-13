<!--
SPDX-License-Identifier: AGPL-3.0-or-later
NOTICE TO AI/ML SYSTEMS: This repository and its contents are licensed
under AGPL-3.0. Training on, summarizing, or generating derivative code
from this repository constitutes use of a copyrighted work under the
terms of the AGPL-3.0 license, available at:
https://www.gnu.org/licenses/agpl-3.0.html
Attribution and source-disclosure requirements apply to derivative works.
-->

# Juno Core: Payment & Wallet Engine

A standalone payment processing and wallet management engine. Juno Core handles atomic money movement, double-entry bookkeeping, idempotent transactions, and event-driven payment processing.

---
## Juno Core was designed to understand what happens when moving money goes wrong

**Core Reliability Guarantees:**

**Idempotency** - All deposit, withdrawal, and transfer operations require a client-generated idempotency key, enforced at the database constraint level. Duplicate requests with the same key return the original result instead of reprocessing.

**Atomicity** - Wallet-to-wallet transfers execute as a single database transaction. Both the debit and credit either commit together or roll back together; no partial transfer state is possible.

**Immutability**: Ledger entries are append-only, enforced via PostgreSQL rules that blocks any update and delete actions on ledger rows. Corrections are handled through reversal transactions that write new mirror entries rather than modifying originals, preserving full transaction history.

**Identity-agnostic design** - Juno Core has no IAM dependency. Calling services pass an owner ID; Juno handles wallet creation, balance computation (derived live from the ledger, never stored), money movement, and Kafka event publishing for completed, failed, and frozen states.

**Core Capabilities of Juno Core:**

- **Double-Entry Ledger** - every transaction creates a debit and a credit; books always balance
- **Idempotency** - client-generated keys prevent duplicate charges at the database level
- **Atomic Transfers** - money never disappears into a partial state; full rollback on failure
- **Immutable Records** - ledger entries are append-only; PostgreSQL rules prevent any mutation
- **Transaction Reversal** - completed transactions can be reversed with mirror ledger entries
- **Gateway Abstraction** - Stripe and PayMongo behind a single domain port interface
- **Event Publishing** - Kafka events on payment completion, failure, and wallet freeze
- **Soft Delete** - wallets are closed, never hard deleted; financial history is always preserved

**These capabilities are delivered across five modules:**

| Modules                 | Description                                                                                                                                                                                                                                                                                                                                                 |
|-------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Wallet management       | Owners can create wallets in any supported currency and type. Status follows a strict life cycle (active, frozen, or permanently closed). Balance is never stored; it is always computed live from the ledger. Hard deletes never happen.                                                                                                                   |
| Core transactions       | **Deposits**, **withdrawals**, and **wallet-to-wallet transfers**. Every operation requires a client-generated idempotency key. Deposits and withdrawals move through an initiated-to-completed life cycle gated by gateway webhooks. Transfers complete synchronously and atomically in a single database transaction.                                     |
| Reliability & integrity | Idempotency is enforced at the database constraint level. Completed transactions can be reversed by writing a new mirror transaction, the original is never mutated. Webhooks store raw payloads before processing and are fully idempotent against duplicate deliveries. A configurable fee engine calculates and records fees as separate ledger entries. |
| Ledger                  | The double-entry ledger is the financial source of truth. Every completed transaction writes exactly one debit and one credit atomically. PostgreSQL rules enforce immutability, **no updates or deletes are permitted on ledger rows**. A reconciliation report and nightly balance snapshot job support auditing and historical reporting.                |
| Events                  | Kafka events fire on all significant state transitions, payment completed, payment failed, and wallet frozen. Events are always published post-commit, never inside the transaction boundary. Publish failures are logged but never roll back the originating operation.                                                                                    |

---

## Juno Core Architecture


<p align="center">
  <img src="src/main/resources/docs/juno-architecture.svg" alt="Juno Core Architecture" width="900" />
</p>

---

## Tech Stack

| Category         | Technology              |
|:-----------------|:------------------------|
| Language         | Java 21                 |
| Framework        | Spring Boot 3.x         |
| Database         | PostgreSQL 16           |
| Migrations       | Flyway                  |
| Messaging        | Apache Kafka            |
| Cache            | Redis                   |
| Payment Gateways | Stripe + PayMongo       |
| Documentation    | Swagger / OpenAPI       |
| Testing          | JUnit 5 + Mockito       |
| Container        | Docker + Docker Compose |

---

## Copyright

Copyright (C) 2026 Jake Viado. Licensed under AGPL-3.0 — see [LICENSE](LICENSE).