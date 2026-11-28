## Introduction

Setting up JUNO requires configuring third-party payment gateways, which involves creating developer accounts for both Stripe and PayMongo. This **Project Setup Guide** will walk you through getting all JUNO services up and running locally.

**Note on Payment Gateways:**

Core wallet features such as wallet creation, balances, and internal transfers will work entirely independently. On the other hand, a valid Stripe and PayMongo keys are only required if you want to test deposits, withdrawals, and webhook settlements.

##

---

### Project Requirements
To have JUNO services up and running, you must have one of the following:

| Requirement            | Notes                                                                   |
|------------------------|-------------------------------------------------------------------------|
| JDK 21                 | Gradle toolchain is set to 21                                           |
| Docker + Compose       | Runs PostgreSQL, Redis and Kafka locally                                |
| Node.js                | Only needed for the Web app                                             |
| Stripe account         | Test mode is enough. Provides the secret key and webhook signing secret |
| PayMongo account       | Test mode is enough. Provides the secret key and webhook signing secret |
| Stripe CLI             | Forwards Stripe webhooks to your local gateway                          |
| Tunnel tool (optional) | ngrok or cloudflared. PayMongo needs a public URL to deliver webhooks   |

###

---

### Preparing Configuration

Copy the example file and fill in your own values:
```bash
cp .env.example .env
```
_Note that `.env` is already gitignored and must never be committed._


| Variable                   | Used by      | Where to get it                                                       |
|----------------------------|--------------|-----------------------------------------------------------------------|
| `POSTGRES_USER`            | Compose      | Any value for local development                                       |
| `POSTGRES_PASSWORD`        | Compose      | Any value for local development                                       |
| `POSTGRES_DB`              | Compose      | Defaults to `juno`                                                    |
| `JWT_SECRET`               | Gateway      | Generate with `openssl rand -base64 32`                               |
| `STRIPE_SECRET_KEY`        | Core         | Stripe Dashboard → Developers → API keys (test mode, `sk_test_...`)   |
| `STRIPE_WEBHOOK_SECRET`    | Core         | Printed by `stripe listen` (`whsec_...`)                              |
| `PAYMONGO_SECRET_KEY`      | Core         | PayMongo Dashboard → Developers → API keys (test mode)                |
| `PAYMONGO_WEBHOOK_SECRET`  | Core         | Shown when you create a webhook in the PayMongo Dashboard             |

**for Payment Gateways, use test-mode keys only.** 

Never commit real keys, and never use live keys on a development machine.

###

---

### Start Services

1. Booting up infrastructure

```bash
docker compose up -d  # PostgreSQL, Redis, Kafka
docker compose ps     # then wait until all services are running/healthy
```

2. Start the Core and Gateway services via:

```bash
./gradlew bootRun --parallel

# optional: log every SQL statement while developing
SPRING_PROFILES_ACTIVE=dev ./gradlew bootRun --parallel
```

> The schema is created by Flyway migrations and Hibernate only validates it, so data now
> survives restarts. To reset the database, run `docker compose down -v` and start again.

3. Forward the webhooks (needed for deposit and payout settlement)

```bash
# Stripe: prints the whsec_... value to use as STRIPE_WEBHOOK_SECRET
stripe listen --forward-to localhost:8000/api/v1/webhooks/stripe

# PayMongo: expose the gateway, then register the URL in the PayMongo Dashboard
ngrok http 8000

# Webhook URL: https://<your-tunnel>/api/v1/webhooks/paymongo
```

4. Verify

```bash
curl -i http://localhost:8000/actuator/health
```

Gateway Ports
- Client (Web) shall talk to the gateway on port `8000`. 
- The core on `8080` is an internal service and must not be exposed publicly.


###

--- 

### References

- Stripe API Reference: https://docs.stripe.com/api
- PayMongo API Reference: https://docs.paymongo.com/reference/getting-started-with-your-api