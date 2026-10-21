
## Introduction 

**JUNO** is a full-stack e-wallet and payment processing application built with six microservices, demonstrating modern cloud-native architecture using Java, Spring Boot, Spring Gateway, Angular, Docker, and Kubernetes.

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

**The system features services packaged in this monorepo structure:**

| **Service** | **Stack**                         | **Description**                                                                                                                           |
|-------------|-----------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------|
| **Web**     | Angular                           | Consumer wallet presentation layer and UI components                                                                                      |
| **Gateway** | Spring Cloud Gateway, Redis       | API routing, Auth0 JWT verification, rate limiting, HMAC validation, and circuit breaking                                                 |
| **Core**    | Java 21, Spring Boot, PostgreSQL  | Wallet management & payment processing engine, Double-entry ledger, Idempotency checks, Embedded risk rules, Transactional Outbox pattern |
| **Kafka**   | Apache Kafka                      | Event bus for asynchronous messaging                                                                                                      |
| **Notify**  | Spring Boot, Redis, Resend/Twilio | Kafka consumer, Email/SMS delivery, Exponential backoff retries                                                                           |
| **Infra**   | Terraform, GCP, GitLab CI         | Infrastructure as Code, Secret management, Deployment pipelines                                                                           |


### Disclaimer
JUNO is a personal hobby project for educational purposes and is not a real financial or banking brand.

### License
Licensed under the GNU AGPLv3 License - see [LICENSE](LICENSE) file for details.
