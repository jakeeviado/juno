
## Introduction 

**JUNO** is a full-stack e-wallet and payment processing application composed of four services (Web, Gateway, Core, Notify) and shared infrastructure, demonstrating modern cloud-native architecture using Java, Spring Boot, Spring Gateway, Angular, Docker, and Kubernetes.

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
    Kafka e7@-->|Consume| Notify["Notify<br>Email / SMS"]
    Notify e8@-.->|Delivers| User["Customer"]

    Web:::client
    Provider:::external
    User:::external
    Gateway:::service
    Core:::service
    Notify:::service
    Redis:::store
    Postgres:::store
    Kafka:::store

    classDef client fill:#f9f9f9,stroke:#333,stroke-width:2px,color:#1f2937
    classDef service fill:#eef2ff,stroke:#6366f1,stroke-width:2px,color:#1f2937
    classDef store fill:#ecfdf5,stroke:#10b981,stroke-width:2px,color:#1f2937
    classDef external fill:#fff7ed,stroke:#f97316,stroke-width:2px,color:#1f2937

    e1@{ animation: fast }
    e2@{ animation: slow }
    e3@{ animation: fast }
    e4@{ animation: slow }
    e5@{ animation: slow }
    e6@{ animation: fast }
    e7@{ animation: fast }
    e8@{ animation: slow }
```

### Services & Infrastructure

The monorepo contains the following services and infrastructure:

| **Service**            | **Implemented in**                | **Service Purpose**                                                                                            |
|------------------------|-----------------------------------|----------------------------------------------------------------------------------------------------------------|
| **[Web](web)**         | Angular                           | Consumer wallet presentation layer and UI components                                                           |
| **[Gateway](gateway)** | Spring Cloud Gateway, Redis       | API routing, JWT verification, identity forwarding, rate limiting, and circuit breaking                        |
| **[Core](core)**       | Java 21, Spring Boot, PostgreSQL  | Wallet management and payment processing engine, double-entry ledger, idempotency checks, webhook verification |
| **Kafka**              | Apache Kafka                      | Event bus for asynchronous messaging                                                                           |
| **Notify**             | Spring Boot, Redis, Resend/Twilio | Kafka consumer, email/SMS delivery, exponential backoff retries                                                |
| **Infra**              | Terraform, GCP, GitLab CI         | Infrastructure as code, secret management, deployment pipelines                                                |


### Documentation
- [Project Setup Guide](SETUP.md) - Setup Guide to have JUNO services up and running
- [Core: Fee Calculation Engine Guide](core/src/main/resources/docs/modules/fee-engine.md) - Includes how the fee engine works and some configurations you can customize.

### Disclaimer
JUNO is a personal hobby project for educational purposes and is not a real financial or banking brand.

### License
Licensed under the GNU AGPLv3 - see [LICENSE](LICENSE) file for details.
