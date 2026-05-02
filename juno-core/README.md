# Juno: Core Payment & Wallet Engine

A standalone, production-grade payment processing and wallet management engine built for real financial engineering. Juno handles atomic money movement, double-entry bookkeeping, idempotent transactions, and event-driven payment processing, the financial core that any platform can plug into.

---

## Juno was built to understand what happens when moving money goes wrong.

Three problems sit at the core of every trustworthy payment engine:

**Idempotency.** A customer hits pay twice. The network drops mid-request.
A retry fires unexpectedly. The system must process the payment exactly once—no double charges, 
no silent failures. Juno enforces this with a unique key
on every transaction. Send the same request twice, you get the same result back.
No second charge. Ever.

**Atomicity.** A transfer takes money from one wallet and puts it in another.
Two steps. If step two fails after step one succeeds, the money is gone.
Juno treats both steps as one—either both happen or neither does.
There is no in-between.

**Immutability.** When something goes wrong with a payment, you cannot go back
and edit the record. You fix it by writing a new one. Every transaction in Juno
is permanent. Nothing gets deleted. Nothing gets changed. If you need to undo
something, Juno writes a reversal—the original record stays exactly as it was.
The full history is always there.

These are not academic concepts. They are the difference between a system that 
handles money and one that can be trusted with it.

Juno is also designed as a standalone microservice plugin. 
It has no IAM dependency and no opinion about whom the user is. 
Any platform that needs payments passes an owner ID. 
Juno creates the wallet, moves the money, and publishes the events. 
Identity is someone else's problem.

Beyond the technical goals, Juno exists to build genuine fintech domain knowledge.

---

## Core

- **Double-Entry Ledger** - every transaction creates a debit and a credit; books always balance
- **Idempotency** - client-generated keys prevent duplicate charges at the database level
- **Atomic Transfers** - money never disappears into a partial state; full rollback on failure
- **Immutable Records** - ledger entries are append-only; PostgreSQL rules prevent any mutation
- **Transaction Reversal** - completed transactions can be reversed with mirror ledger entries
- **Gateway Abstraction** - Stripe and PayMongo behind a single domain port interface
- **Event Publishing** - Kafka events on payment completion, failure, and wallet freeze
- **Soft Delete** - wallets are closed, never hard deleted; financial history is always preserved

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