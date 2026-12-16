## Core: Complete Transaction Cycles Sequence Diagrams

## Deposit

```mermaid
sequenceDiagram
    actor User as Account Holder
    participant Core
    participant DB as PostgreSQL
    participant PG as Stripe / PayMongo

    User->>Core: POST /api/v1/transaction/deposit
    Core->>DB: Check idempotency key and wallet status
    Core->>Core: Calculate fee
    Core->>PG: Create payment intent
    PG-->>Core: Gateway reference
    Core->>DB: Save transaction (INITIATED)
    Core-->>User: Transaction

    PG->>Core: Webhook (signed)
    Core->>Core: Verify signature
    Core->>DB: Store webhook, skip if duplicate
    Core-->>PG: 200 OK
    Note over Core,DB: Processed asynchronously after commit
    alt Payment succeeded
        Core->>DB: Lock transaction and wallets
        Core->>DB: Ledger: float to wallet (amount - fee)
        Core->>DB: Ledger: float to fee wallet (fee)
        Core->>DB: Mark COMPLETED
    else Payment failed
        Core->>DB: Mark FAILED
    end
```

## Withdrawal

```mermaid
sequenceDiagram
    actor User as Account Holder
    participant Core
    participant DB as PostgreSQL
    participant PG as Stripe / PayMongo

    User->>Core: POST /api/v1/transaction/withdraw
    Core->>Core: Calculate fee
    rect rgba(99, 102, 241, 0.15)
        Note over Core,DB: DB transaction 1: reserve
        Core->>DB: Lock wallets, check idempotency and balance
        Core->>DB: Save PENDING, ledger: wallet to hold (amount + fee)
    end
    Core->>PG: Create payment intent (no DB transaction)
    alt Gateway call fails
        Core->>DB: Ledger: hold to wallet, mark FAILED
        Core-->>User: Error
    else Gateway accepts
        PG-->>Core: Gateway reference
        Core->>DB: Attach gateway reference
        Core-->>User: Transaction (PENDING)
    end

    PG->>Core: Webhook (signed)
    Core->>DB: Store webhook, skip if duplicate
    Core-->>PG: 200 OK
    alt Payout confirmed
        Core->>DB: Ledger: hold to float (amount), hold to fee wallet (fee)
        Core->>DB: Mark COMPLETED
    else Payout failed
        Core->>DB: Ledger: hold to wallet (amount + fee)
        Core->>DB: Mark FAILED
    end
```

## Transfer

```mermaid
sequenceDiagram
    actor User as Account Holder
    participant Core
    participant DB as PostgreSQL
    participant Kafka

    User->>Core: POST /api/v1/transaction/transfer
    Core->>DB: Check idempotency key
    alt Already processed
        Core-->>User: Original transaction
    else New request
        Core->>Core: Calculate fee
        Core->>DB: Lock wallets, recheck idempotency
        Core->>DB: Validate currency, status and funds
        Core->>DB: Save transaction and ledger entries
        Core->>DB: Mark COMPLETED and commit
        Core-)Kafka: PaymentCompleted (after commit)
        Core-->>User: Transaction
    end
```
