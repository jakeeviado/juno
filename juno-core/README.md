# Juno Core: Payment & Wallet Engine

A standalone payment processing and wallet management engine. Juno Core handles atomic money movement, double-entry bookkeeping, idempotent transactions, and event-driven payment processing.

---
## Juno Core was designed to understand what happens when moving money goes wrong

Three problems sit at the core of every trustworthy payment engine:

**Idempotency.** A customer hits pay twice. The network drops mid-request. A retry fires unexpectedly. The system must process the payment exactly once. No double charges, no silent failures.

**Atomicity.** A transfer takes money from one wallet and puts it in another. Two steps. If step two fails after step one succeeds, the money is gone. Juno treats both steps as one. Either both happen or neither does. There is no in-between.

**Immutability.** When something goes wrong with a payment, you cannot go back and edit the record. You fix it by writing a new one. Every transaction is permanent. Nothing gets deleted. Nothing gets changed. The original record stays exactly as it was and the full history is always there.

Juno Core is also designed as a standalone microservice plugin. It has no IAM dependency and no opinion about who the user is. Any platform that needs payments passes an owner ID. Juno creates the wallet, moves the money, and publishes the events. Identity is someone else's problem.

---
## Core Capabilities of Juno Core

- **Double-Entry Ledger** - every transaction creates a debit and a credit; books always balance
- **Idempotency** - client-generated keys prevent duplicate charges at the database level
- **Atomic Transfers** - money never disappears into a partial state; full rollback on failure
- **Immutable Records** - ledger entries are append-only; PostgreSQL rules prevent any mutation
- **Transaction Reversal** - completed transactions can be reversed with mirror ledger entries
- **Gateway Abstraction** - Stripe and PayMongo behind a single domain port interface
- **Event Publishing** - Kafka events on payment completion, failure, and wallet freeze
- **Soft Delete** - wallets are closed, never hard deleted; financial history is always preserved

**These capabilities are delivered across five modules:**

| Modules                 | Description                                                                                                                                                                                                                                                                                                                                                 |
|-------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Wallet management       | Owners can create wallets in any supported currency and type. Status follows a strict life cycle (active, frozen, or permanently closed). Balance is never stored; it is always computed live from the ledger. Hard deletes never happen.                                                                                                                   |
| Core transactions       | **Deposits**, **withdrawals**, and **wallet-to-wallet transfers**. Every operation requires a client-generated idempotency key. Deposits and withdrawals move through an initiated-to-completed life cycle gated by gateway webhooks. Transfers complete synchronously and atomically in a single database transaction.                                     |
| Reliability & integrity | Idempotency is enforced at the database constraint level. Completed transactions can be reversed by writing a new mirror transaction, the original is never mutated. Webhooks store raw payloads before processing and are fully idempotent against duplicate deliveries. A configurable fee engine calculates and records fees as separate ledger entries. |
| Ledger                  | The double-entry ledger is the financial source of truth. Every completed transaction writes exactly one debit and one credit atomically. PostgreSQL rules enforce immutability, **no updates or deletes are permitted on ledger rows**. A reconciliation report and nightly balance snapshot job support auditing and historical reporting.                |
| Events                  | Kafka events fire on all significant state transitions, payment completed, payment failed, and wallet frozen. Events are always published post-commit, never inside the transaction boundary. Publish failures are logged but never roll back the originating operation.                                                                                    |

---

## Architecture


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
## Relation to Juno Suite

Juno Suite is a personal project - a collection of production-grade financial microservices built to understand and demonstrate real-world backend engineering across payments, ledgering, analytics, infrastructure, notifications, and fraud detection.