
### JUNO: E-wallet and Payment Processing Fullstack Application

_JUNO is a sample cloud-first application with six (6) microservices application showcasing Java, Microservices, Kubernetes, and Google Cloud!_

```mermaid
---

config:

layout: dagre

---

flowchart LR

Web["Web"] --> Gateway["Gateway"]

Gateway --> Core["Core"]

Core --> Kafka["Kafka"]

Kafka --> Notify["Notify"]

Infra["Infra"]
```

| **Service** | **Stack**                         | **Description**                                                                                                                           |
| ----------- | --------------------------------- |-------------------------------------------------------------------------------------------------------------------------------------------|
| **Web**     | Angular                           | Consumer wallet presentation layer and UI components                                                                                      |
| **Gateway** | Spring Cloud Gateway, Redis       | API protection layer, Auth0 JWT verification, Rate limiting, HMAC validation, Circuit breaking                                            |
| **Core**    | Java 21, Spring Boot, PostgreSQL  | Wallet management & payment processing engine, Double-entry ledger, Idempotency checks, Embedded risk rules, Transactional Outbox pattern |
| **Kafka**   | Apache Kafka                      | Event bus for asynchronous messaging                                                                                                      |
| **Notify**  | Spring Boot, Redis, Resend/Twilio | Kafka consumer, Email/SMS delivery, Exponential backoff retries                                                                           |
| **Infra**   | Terraform, GCP, GitLab CI         | Infrastructure as Code, Secret management, Deployment pipelines                                                                           |

![visitor counter](https://komarev.com/ghpvc/?username=jakeeviado&repo=juno-mono&color=lightgrey&style=pixel&label=)

