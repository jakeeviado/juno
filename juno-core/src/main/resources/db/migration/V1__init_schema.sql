-- Enable UUID generation
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- WALLETS
CREATE TABLE wallets (
    id           UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id     UUID            NOT NULL,
    type         VARCHAR(50)     NOT NULL DEFAULT 'PERSONAL',
    currency     VARCHAR(10)     NOT NULL DEFAULT 'PHP',
    status       VARCHAR(50)     NOT NULL DEFAULT 'ACTIVE',
    created_at   TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    deleted_at   TIMESTAMPTZ     NULL
);

-- TRANSACTIONS
CREATE TABLE transactions (
    id                      UUID            NOT NULL DEFAULT gen_random_uuid(),
    idempotency_key         VARCHAR(255)    NOT NULL,
    source_wallet_id        UUID            NULL REFERENCES wallets(id),
    destination_wallet_id   UUID            NULL REFERENCES wallets(id),
    amount                  NUMERIC(19, 4)  NOT NULL CHECK (amount > 0),
    fee_amount              NUMERIC(19, 4)  NOT NULL DEFAULT 0.0000 CHECK (fee_amount >= 0),
    currency                VARCHAR(10)     NOT NULL,
    type                    VARCHAR(50)     NOT NULL,
    status                  VARCHAR(50)     NOT NULL DEFAULT 'INITIATED',
    gateway_reference       VARCHAR(255)    NULL,
    gateway_provider        VARCHAR(50)     NULL,
    metadata                JSONB           NULL,
    failure_reason          TEXT            NULL,
    reversed_by             UUID            NULL,
    created_at              TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_transactions PRIMARY KEY (id),
    CONSTRAINT uq_idempotency_key UNIQUE (idempotency_key)
);

-- LEDGER ENTRIES (append-only, never updated or deleted)
CREATE TABLE ledger_entries (
    id               UUID            NOT NULL DEFAULT gen_random_uuid(),
    transaction_id   UUID            NOT NULL REFERENCES transactions(id),
    wallet_id        UUID            NOT NULL REFERENCES wallets(id),
    type             VARCHAR(50)     NOT NULL,
    amount           NUMERIC(19, 4)  NOT NULL CHECK (amount > 0),
    currency         VARCHAR(10)     NOT NULL,
    balance_before   NUMERIC(19, 4)  NOT NULL,
    balance_after    NUMERIC(19, 4)  NOT NULL,
    created_at       TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

CONSTRAINT pk_ledger_entries PRIMARY KEY (id)
);

CREATE RULE no_update_ledger AS ON UPDATE TO ledger_entries DO INSTEAD NOTHING;
CREATE RULE no_delete_ledger AS ON DELETE TO ledger_entries DO INSTEAD NOTHING;

-- PAYMENT GATEWAY WEBHOOKS
CREATE TABLE payment_gateway_webhooks (
    id               UUID            NOT NULL DEFAULT gen_random_uuid(),
    provider         VARCHAR(50)     NOT NULL,
    event_type       VARCHAR(255)    NOT NULL,
    event_id         VARCHAR(255)    NOT NULL,
    payload          JSONB           NOT NULL,
    processed        BOOLEAN         NOT NULL DEFAULT FALSE,
    processed_at     TIMESTAMPTZ     NULL,
    failure_reason   TEXT            NULL,
    received_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_payment_gateway_webhooks PRIMARY KEY (id),
    CONSTRAINT uq_webhook_event_id UNIQUE (provider, event_id)
);

-- DAILY BALANCE SNAPSHOTS
CREATE TABLE balance_snapshots (
    id              UUID            NOT NULL DEFAULT gen_random_uuid(),
    wallet_id       UUID            NOT NULL REFERENCES wallets(id),
    snapshot_date   DATE            NOT NULL,
    balance         NUMERIC(19, 4)  NOT NULL,
    currency        VARCHAR(10)     NOT NULL,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

    CONSTRAINT pk_balance_snapshots PRIMARY KEY (id),
    CONSTRAINT uq_wallet_snapshot_date UNIQUE (wallet_id, snapshot_date)
);

-- INDEXES
CREATE INDEX idx_wallets_owner_id     ON wallets (owner_id);
CREATE INDEX idx_wallets_status       ON wallets (status);
CREATE INDEX idx_wallets_deleted_at   ON wallets (deleted_at) WHERE deleted_at IS NULL;

CREATE INDEX idx_transactions_source_wallet      ON transactions (source_wallet_id);
CREATE INDEX idx_transactions_destination_wallet ON transactions (destination_wallet_id);
CREATE INDEX idx_transactions_status             ON transactions (status);
CREATE INDEX idx_transactions_type               ON transactions (type);
CREATE INDEX idx_transactions_created_at         ON transactions (created_at DESC);
CREATE INDEX idx_transactions_gateway_reference  ON transactions (gateway_reference) WHERE gateway_reference IS NOT NULL;

CREATE INDEX idx_ledger_wallet_id        ON ledger_entries (wallet_id);
CREATE INDEX idx_ledger_transaction_id   ON ledger_entries (transaction_id);
CREATE INDEX idx_ledger_created_at       ON ledger_entries (created_at DESC);

CREATE INDEX idx_webhooks_provider      ON payment_gateway_webhooks (provider);
CREATE INDEX idx_webhooks_processed     ON payment_gateway_webhooks (processed) WHERE processed = FALSE;
CREATE INDEX idx_webhooks_received_at   ON payment_gateway_webhooks (received_at DESC);

CREATE INDEX idx_snapshots_wallet_id     ON balance_snapshots (wallet_id);
CREATE INDEX idx_snapshots_date          ON balance_snapshots (snapshot_date DESC);

-- VIEWS
CREATE VIEW wallet_balances AS
SELECT
    w.id            AS wallet_id,
    w.owner_id,
    w.type,
    w.currency,
    w.status,
    COALESCE(
            SUM(
                    CASE
                        WHEN le.type = 'CREDIT' THEN  le.amount
                        WHEN le.type = 'DEBIT'  THEN -le.amount
                        ELSE 0
                        END
            ), 0
    ) AS balance
FROM wallets w
         LEFT JOIN ledger_entries le ON le.wallet_id = w.id
WHERE w.deleted_at IS NULL
GROUP BY w.id, w.owner_id, w.type, w.currency, w.status;

-- FUNCTIONS & TRIGGERS
CREATE OR REPLACE FUNCTION update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_wallets_updated_at
    BEFORE UPDATE ON wallets
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();

CREATE TRIGGER trg_transactions_updated_at
    BEFORE UPDATE ON transactions
    FOR EACH ROW EXECUTE FUNCTION update_updated_at();