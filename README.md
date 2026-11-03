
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

    classDef client fill:#f9f9f9,stroke:#333,stroke-width:2px
    classDef service fill:#eef2ff,stroke:#6366f1,stroke-width:2px
    classDef store fill:#ecfdf5,stroke:#10b981,stroke-width:2px
    classDef external fill:#fff7ed,stroke:#f97316,stroke-width:2px

    e1@{ animation: fast }
    e2@{ animation: slow }
    e3@{ animation: fast }
    e4@{ animation: slow }
    e5@{ animation: slow }
    e6@{ animation: fast }
    e7@{ animation: fast }
    e8@{ animation: slow }
```

**The monorepo contains the following services and infrastructure:**

| **Service**            | **Stack**                         | **Description**                                                                                                      |
|------------------------|-----------------------------------|----------------------------------------------------------------------------------------------------------------------|
| **[Web](web)**         | Angular                           | Consumer wallet presentation layer and UI components                                                                 |
| **[Gateway](gateway)** | Spring Cloud Gateway, Redis       | API routing, JWT verification, identity forwarding, rate limiting, and circuit breaking                              |
| **[Core](core)**       | Java 21, Spring Boot, PostgreSQL  | Wallet management and payment processing engine, double-entry ledger, idempotency checks, webhook verification       |
| **Kafka**              | Apache Kafka                      | Event bus for asynchronous messaging                                                                                 |
| **Notify**             | Spring Boot, Redis, Resend/Twilio | Kafka consumer, email/SMS delivery, exponential backoff retries                                                      |
| **Infra**              | Terraform, GCP, GitLab CI         | Infrastructure as code, secret management, deployment pipelines                                                      |

[//]: # (---)

[//]: # (### Prerequisites)

[//]: # ()
[//]: # (| Requirement                | Notes                                                                    |)

[//]: # (|----------------------------|--------------------------------------------------------------------------|)

[//]: # (| **JDK 21**                 | Gradle toolchain is set to 21                                            |)

[//]: # (| **Docker + Compose**       | Runs PostgreSQL, Redis and Kafka locally                                 |)

[//]: # (| **Node.js**                | Only needed for the Web app                                              |)

[//]: # (| **Stripe account**         | Test mode is enough. Provides the secret key and webhook signing secret  |)

[//]: # (| **PayMongo account**       | Test mode is enough. Provides the secret key and webhook signing secret  |)

[//]: # (| **Stripe CLI**             | Forwards Stripe webhooks to your local gateway                           |)

[//]: # (| **Tunnel tool** &#40;optional&#41; | ngrok or cloudflared. PayMongo needs a public URL to deliver webhooks    |)

[//]: # ()
[//]: # (### Configuration)

[//]: # ()
[//]: # (Copy the example file and fill in your own values. `.env` is gitignored and must never be committed.)

[//]: # ()
[//]: # (```bash)

[//]: # (cp .env.example .env)

[//]: # (```)

[//]: # ()
[//]: # (| Variable                   | Used by      | Where to get it                                                       |)

[//]: # (|----------------------------|--------------|-----------------------------------------------------------------------|)

[//]: # (| `POSTGRES_USER`            | Compose      | Any value for local development                                       |)

[//]: # (| `POSTGRES_PASSWORD`        | Compose      | Any value for local development                                       |)

[//]: # (| `POSTGRES_DB`              | Compose      | Defaults to `juno`                                                    |)

[//]: # (| `JWT_SECRET`               | Gateway      | Generate with `openssl rand -base64 32`                               |)

[//]: # (| `STRIPE_SECRET_KEY`        | Core         | Stripe Dashboard → Developers → API keys &#40;test mode, `sk_test_...`&#41;   |)

[//]: # (| `STRIPE_WEBHOOK_SECRET`    | Core         | Printed by `stripe listen` &#40;`whsec_...`&#41;                              |)

[//]: # (| `PAYMONGO_SECRET_KEY`      | Core         | PayMongo Dashboard → Developers → API keys &#40;test mode&#41;                |)

[//]: # (| `PAYMONGO_WEBHOOK_SECRET`  | Core         | Shown when you create a webhook in the PayMongo Dashboard             |)

[//]: # ()
[//]: # (> **Use test-mode keys only.** Never commit real keys, and never use live keys on a development machine.)

[//]: # ()
[//]: # (### Quick Start)

[//]: # ()
[//]: # (**1. Start the infrastructure**)

[//]: # (```bash)

[//]: # (docker compose up -d        # PostgreSQL, Redis, Kafka)

[//]: # (docker compose ps           # wait until all services are healthy)

[//]: # (```)

[//]: # ()
[//]: # (**2. Start the services**)

[//]: # (```bash)

[//]: # (./gradlew bootRun --parallel)

[//]: # (```)

[//]: # ()
[//]: # (**3. Forward webhooks** &#40;needed for deposit and payout settlement&#41;)

[//]: # (```bash)

[//]: # (# Stripe: prints the whsec_... value to use as STRIPE_WEBHOOK_SECRET)

[//]: # (stripe listen --forward-to localhost:8000/api/v1/webhooks/stripe)

[//]: # ()
[//]: # (# PayMongo: expose the gateway, then register the URL in the PayMongo Dashboard)

[//]: # (ngrok http 8000)

[//]: # (# Webhook URL: https://<your-tunnel>/api/v1/webhooks/paymongo)

[//]: # (```)

[//]: # ()
[//]: # (**4. Verify**)

[//]: # (```bash)

[//]: # (curl -i http://localhost:8000/actuator/health)

[//]: # (```)

[//]: # ()
[//]: # (Clients talk to the gateway on port `8000`. The core on `8080` is an internal service and must not be exposed publicly.)

[//]: # ()
[//]: # (> Wallet creation, balance and transfers work without the payment providers. Deposits, withdrawals and webhook settlement need valid Stripe and PayMongo keys.)

### Disclaimer
JUNO is a personal hobby project for educational purposes and is not a real financial or banking brand.

### License
Licensed under the GNU AGPLv3 License - see [LICENSE](LICENSE) file for details.
