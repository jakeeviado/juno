## Core: Entity Relationship Diagram

Based on the Flyway migration `V1__init_schema.sql`.

```mermaid
erDiagram
    wallets |o--o{ transactions : "source"
    wallets |o--o{ transactions : "destination"
    transactions ||--o{ ledger_entries : "records"
    wallets ||--o{ ledger_entries : "affects"
    wallets ||--o{ balance_snapshots : "has"

    wallets {
        uuid id PK
        uuid owner_id
        varchar type
        varchar currency
        varchar status
        timestamptz created_at
        timestamptz updated_at
        timestamptz deleted_at
    }
    transactions {
        uuid id PK
        varchar idempotency_key UK
        uuid source_wallet_id FK
        uuid destination_wallet_id FK
        numeric amount
        numeric fee_amount
        varchar currency
        varchar type
        varchar status
        varchar gateway_reference
        varchar gateway_provider
        jsonb metadata
        text failure_reason
        uuid reversed_by
        timestamptz created_at
        timestamptz updated_at
    }
    ledger_entries {
        uuid id PK
        uuid transaction_id FK
        uuid wallet_id FK
        varchar type
        numeric amount
        varchar currency
        numeric balance_before
        numeric balance_after
        timestamptz created_at
    }
    balance_snapshots {
        uuid id PK
        uuid wallet_id FK
        date snapshot_date
        numeric balance
        varchar currency
        timestamptz created_at
    }
    payment_gateway_webhooks {
        uuid id PK
        varchar provider
        varchar event_type
        varchar event_id
        jsonb payload
        boolean processed
        timestamptz processed_at
        text failure_reason
        timestamptz received_at
    }
```
