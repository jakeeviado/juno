### Setup Guide

This guide gets the system running locally. Deposits and withdrawals go through Stripe and PayMongo, so for those you need a developer account with each.

**Payment gateways are optional for a first look.** Wallet creation, balances and transfers work without any keys. You only need valid Stripe and PayMongo test keys to try deposits, withdrawals and webhook settlement.

---

### Project Requirements
To run the system locally you need:

| Requirement            | Notes                                                                   |
|------------------------|-------------------------------------------------------------------------|
| JDK 21                 | Gradle toolchain is set to 21                                           |
| Docker + Compose       | Runs PostgreSQL, Redis and Kafka locally                                |
| Node.js                | Only needed for the Web app                                             |
| Stripe account         | Test mode is enough. Provides the secret key and webhook signing secret |
| PayMongo account       | Test mode is enough. Provides the secret key and webhook signing secret |
| Stripe CLI             | Forwards Stripe webhooks to your local gateway                          |
| Tunnel tool (optional) | ngrok or cloudflared. PayMongo needs a public URL to deliver webhooks   |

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

3. Create the system wallets (first run only)

Fees, deposit settlement and the Stripe/PayMongo float accounts each use a fixed system wallet, and nothing creates them for you yet. Run this once, after Core has started and applied its migrations:

```bash
docker compose exec postgres psql -U <POSTGRES_USER> -d <POSTGRES_DB> -c "
INSERT INTO wallets (id, owner_id, type, currency, status) VALUES
  ('00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000000', 'FLOAT', 'PHP', 'ACTIVE'), -- fees
  ('11111111-1111-1111-1111-111111111111', '00000000-0000-0000-0000-000000000000', 'FLOAT', 'PHP', 'ACTIVE'), -- Stripe float
  ('22222222-2222-2222-2222-222222222222', '00000000-0000-0000-0000-000000000000', 'FLOAT', 'PHP', 'ACTIVE')  -- PayMongo float
ON CONFLICT (id) DO NOTHING;"
```

The ids are the defaults in `core/src/main/resources/application.yml`. The withdrawal hold wallet is created by a migration, so it needs no step. If you change any of these ids through environment variables, insert your own rows instead.

4. Forward the webhooks (needed for deposit and payout settlement)

```bash
# Stripe: prints the whsec_... value to use as STRIPE_WEBHOOK_SECRET
stripe listen --forward-to localhost:8000/api/v1/webhooks/stripe

# PayMongo: expose the gateway, then register the URL in the PayMongo Dashboard
ngrok http 8000

# Webhook URL: https://<your-tunnel>/api/v1/webhooks/paymongo
```

5. Verify

```bash
curl -i http://localhost:8000/actuator/health
```

Gateway Ports
- Client (Web) shall talk to the gateway on port `8000`. 
- The core on `8080` is an internal service and must not be exposed publicly.


---

### Run the tests

```bash
./gradlew test
```

Docker must be running. The integration tests start their own PostgreSQL container, so they don't touch your local database.

---

### References

- Stripe API Reference: https://docs.stripe.com/api
- PayMongo API Reference: https://docs.paymongo.com/reference/getting-started-with-your-api