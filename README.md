
## Introduction

**Juno** is a **digital wallet app, in the spirit of GCash or PayPal.** Users can create wallets, add money, send money to each other and cash out. The hard part, and the point of the project, is making sure money is never lost or counted twice, even when requests fail, repeat, or arrive at the same moment.

[![Core: unit and integration tests](https://gitlab.com/thejuno/juno-mono/badges/main/pipeline.svg?key_text=Core:+Unit+and+Integration+tests&key_width=200)](https://gitlab.com/thejuno/juno-mono/-/pipelines)

**Built with** 

Java 21 · Spring Boot · PostgreSQL · Kafka · Redis · Angular · Docker · Stripe & PayMongo APIs · Testcontainers

**Highlights**

- A backend where money can't be lost or double-counted
- Integrating real payment providers (Stripe, PayMongo) and handling their webhooks
- Testing against a real database, including 20 transfers fired at once
- A clean, layered architecture that an automated test keeps honest

**How it works**

- **Ledger-first:** every balance is computed from append-only debit/credit entries, as in real accounting.
- **Safe under concurrency:** wallets are row-locked in a fixed order, so parallel requests can't overdraw one.
- **Idempotent:** a retried request or repeated webhook never moves money twice.
- **Withdrawals reserve funds immediately,** and the gateway is called outside the database transaction.
- **Hexagonal core:** an ArchUnit test fails the build if domain or application code depends on infrastructure.

---

### Services & Infrastructure

Juno is a monorepo of services. The diagram shows how a request travels from the web client to the ledger, how payment providers call back, and where events go afterwards.

Arrow labels say what each connection carries. Blue boxes are Juno services, green boxes are data stores and messaging (Redis, PostgreSQL, Kafka), the orange box is the external payment provider, and the grey box with a solid border is the client. The grey box with a dashed border (Notify) is planned and not built yet.

```mermaid
---
config:
  layout: dagre
---
flowchart LR
    Web["Web<br>Angular"] e1@-->|HTTPS| Gateway["Gateway<br>Spring Cloud Gateway"]
    Provider["Stripe / PayMongo"] e2@-.->|Webhooks| Gateway
    Gateway e3@-->|Routes| Core["Core<br>Spring Boot"]
    Gateway e4@-.->|Rate limits| Redis[("Redis")]
    Core e5@-.->|Ledger| Postgres[("PostgreSQL")]
    Core e6@-->|Events| Kafka{{"Kafka"}}
    Kafka e7@-.->|Planned| Notify["Notify<br>Email / SMS"]
 
    Web:::client
    Provider:::external
    Gateway:::service
    Core:::service
    Notify:::planned
    Redis:::store
    Postgres:::store
    Kafka:::store
 
    classDef client fill:#f9f9f9,stroke:#333,stroke-width:2px,color:#1f2937
    classDef service fill:#eef2ff,stroke:#6366f1,stroke-width:2px,color:#1f2937
    classDef store fill:#ecfdf5,stroke:#10b981,stroke-width:2px,color:#1f2937
    classDef external fill:#fff7ed,stroke:#f97316,stroke-width:2px,color:#1f2937
    classDef planned fill:#f9f9f9,stroke:#999,stroke-width:2px,stroke-dasharray:5 5,color:#6b7280
 
    e1@{ animation: fast }
    e2@{ animation: slow }
    e3@{ animation: fast }
    e4@{ animation: slow }
    e5@{ animation: slow }
    e6@{ animation: fast }
    e7@{ animation: slow }
```

1. **Web to Gateway.** The Angular client sends every request to the Gateway over HTTPS. The Gateway is the single entry point.
2. **Gateway to Core.** The Gateway verifies the JWT, forwards the verified user ID, applies per-user rate limits (counters kept in Redis) and routes the request to Core. A circuit breaker protects Core from cascading failures.
3. **Core and the ledger.** Core owns the business logic: wallets, transfers, deposits, withdrawals and fees. Every balance change is written as double-entry ledger entries in PostgreSQL.
4. **Provider webhooks.** Stripe and PayMongo confirm payments by calling the Gateway. Webhook routes skip JWT authentication and are forwarded unmodified, so Core can verify each provider's signature and settle the payment exactly once.
5. **Events.** After a transaction commits, Core publishes a `PaymentCompleted` event to Kafka. The planned Notify service will consume these events to send email and SMS notifications.

The monorepo holds both built and planned services:

| Service                | Built with                        | What it does                                                      | Status  |
|------------------------|-----------------------------------|-------------------------------------------------------------------|---------|
| **[Web](web)**         | Angular                           | Wallet user interface                                             | Built   |
| **[Gateway](gateway)** | Spring Cloud Gateway, Redis       | Routing, login (JWT) checks, rate limiting, circuit breaking      | Built   |
| **[Core](core)**       | Java 21, Spring Boot, PostgreSQL  | Wallets, ledger, deposits, withdrawals, transfers, webhooks, fees | Built   |
| **Notify**             | Spring Boot, Kafka, Resend/Twilio | Email/SMS notifications                                           | Planned |
| **Infra**              | Terraform, GCP                    | Infrastructure as code and deployment (tests already run in GitLab CI) | Planned |

---

### Run it

```bash
cp .env.example .env            # then fill in your values
docker compose up -d            # PostgreSQL, Redis, Kafka
./gradlew bootRun --parallel    # Core and Gateway
```

Run the tests (Docker must be running):

```bash
./gradlew :core:test
```

### Documentation

- [Setup guide](SETUP.md): get everything running locally
- [Core](core/README.md): modules, endpoints and the withdrawal-hold design
- [Fee engine](core/src/main/resources/docs/modules/fee-engine.md): how fees are chosen and calculated
- [Gateway](gateway/README.md): routing, security and rate limiting
### About

Built by [Jake Matthew Viado](https://gitlab.com/jakeeviado) as a solo project: backend, API gateway and web client. A personal learning project, not a real financial product or brand.

Licensed under the GNU AGPLv3. See the [LICENSE](LICENSE) file for details.