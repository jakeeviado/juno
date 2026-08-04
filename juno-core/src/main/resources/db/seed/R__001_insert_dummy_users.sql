DO $$
DECLARE
    -- User / Owner IDs
    user_a_id UUID := '11111111-1111-1111-1111-111111111111';
    user_b_id UUID := '22222222-2222-2222-2222-222222222222';

    -- Wallet IDs
    wallet_a_id UUID := 'a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11';
    wallet_b_id UUID := 'b0eebc99-9c0b-4ef8-bb6d-6bb9bd380a22';

    -- Transaction IDs
    tx1_id UUID := '10000000-0000-0000-0000-000000000001'; -- Top-up User A (+1,000 PHP)
    tx2_id UUID := '10000000-0000-0000-0000-000000000002'; -- Transfer User A -> User B (250 PHP)
    tx3_id UUID := '10000000-0000-0000-0000-000000000003'; -- Top-up User B (+500 PHP)
    tx4_id UUID := '10000000-0000-0000-0000-000000000004'; -- Transfer User B -> User A (100 PHP)

    -- Fixed Ledger IDs (Static UUIDs allow ON CONFLICT target checking)
    ledger_tx1_a_id UUID := '20000000-0000-0000-0000-000000000001';
    ledger_tx2_a_id UUID := '20000000-0000-0000-0000-000000000002';
    ledger_tx2_b_id UUID := '20000000-0000-0000-0000-000000000003';
    ledger_tx3_b_id UUID := '20000000-0000-0000-0000-000000000004';
    ledger_tx4_b_id UUID := '20000000-0000-0000-0000-000000000005';
    ledger_tx4_a_id UUID := '20000000-0000-0000-0000-000000000006';

    -- Fixed Snapshot IDs
    snap1_id UUID := '30000000-0000-0000-0000-000000000001';
    snap2_id UUID := '30000000-0000-0000-0000-000000000002';
    snap3_id UUID := '30000000-0000-0000-0000-000000000003';
    snap4_id UUID := '30000000-0000-0000-0000-000000000004';
BEGIN

    -- 1. INSERT WALLETS
    INSERT INTO wallets (id, owner_id, type, currency, status, created_at, updated_at)
    VALUES
        (wallet_a_id, user_a_id, 'PERSONAL', 'PHP', 'ACTIVE', NOW() - INTERVAL '5 days', NOW() - INTERVAL '5 days'),
        (wallet_b_id, user_b_id, 'PERSONAL', 'PHP', 'ACTIVE', NOW() - INTERVAL '5 days', NOW() - INTERVAL '5 days')
    ON CONFLICT (id) DO NOTHING;


    -- 2. INSERT TRANSACTIONS
    -- Tx 1: User A Cash-In / Top-up (+1000 PHP)
    INSERT INTO transactions (
        id, idempotency_key, source_wallet_id, destination_wallet_id, amount, currency,
        type, status, gateway_reference, gateway_provider, metadata, created_at, updated_at
    ) VALUES (
        tx1_id, 'idemp-topup-user-a-001', NULL, wallet_a_id, 1000.0000, 'PHP',
        'TOPUP', 'COMPLETED', 'GW-PAY-9901', 'XENDIT', '{"payment_method": "GCASH"}'::jsonb,
        NOW() - INTERVAL '4 days', NOW() - INTERVAL '4 days'
    ) ON CONFLICT (id) DO NOTHING;

    -- Tx 2: User A transfers to User B (250 PHP)
    INSERT INTO transactions (
        id, idempotency_key, source_wallet_id, destination_wallet_id, amount, currency,
        type, status, metadata, created_at, updated_at
    ) VALUES (
        tx2_id, 'idemp-transfer-a-to-b-001', wallet_a_id, wallet_b_id, 250.0000, 'PHP',
        'TRANSFER', 'COMPLETED', '{"note": "Dinner splits"}'::jsonb,
        NOW() - INTERVAL '3 days', NOW() - INTERVAL '3 days'
    ) ON CONFLICT (id) DO NOTHING;

    -- Tx 3: User B Cash-In / Top-up (+500 PHP)
    INSERT INTO transactions (
        id, idempotency_key, source_wallet_id, destination_wallet_id, amount, currency,
        type, status, gateway_reference, gateway_provider, metadata, created_at, updated_at
    ) VALUES (
        tx3_id, 'idemp-topup-user-b-001', NULL, wallet_b_id, 500.0000, 'PHP',
        'TOPUP', 'COMPLETED', 'GW-PAY-9902', 'MAYA', '{"payment_method": "CARD"}'::jsonb,
        NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days'
    ) ON CONFLICT (id) DO NOTHING;

    -- Tx 4: User B transfers back to User A (100 PHP)
    INSERT INTO transactions (
        id, idempotency_key, source_wallet_id, destination_wallet_id, amount, currency,
        type, status, metadata, created_at, updated_at
    ) VALUES (
        tx4_id, 'idemp-transfer-b-to-a-001', wallet_b_id, wallet_a_id, 100.0000, 'PHP',
        'TRANSFER', 'COMPLETED', '{"note": "Coffee reimbursement"}'::jsonb,
        NOW() - INTERVAL '1 day', NOW() - INTERVAL '1 day'
    ) ON CONFLICT (id) DO NOTHING;


    -- 3. INSERT LEDGER ENTRIES
    -- Using fixed primary key IDs bypasses the append-only NO UPDATE/DELETE trigger rules safely.
    INSERT INTO ledger_entries (
        id, transaction_id, wallet_id, type, amount, currency, balance_before, balance_after, created_at
    ) VALUES
        -- Tx 1
        (ledger_tx1_a_id, tx1_id, wallet_a_id, 'CREDIT', 1000.0000, 'PHP', 0.0000, 1000.0000, NOW() - INTERVAL '4 days'),
        -- Tx 2
        (ledger_tx2_a_id, tx2_id, wallet_a_id, 'DEBIT', 250.0000, 'PHP', 1000.0000, 750.0000, NOW() - INTERVAL '3 days'),
        (ledger_tx2_b_id, tx2_id, wallet_b_id, 'CREDIT', 250.0000, 'PHP', 0.0000, 250.0000, NOW() - INTERVAL '3 days'),
        -- Tx 3
        (ledger_tx3_b_id, tx3_id, wallet_b_id, 'CREDIT', 500.0000, 'PHP', 250.0000, 750.0000, NOW() - INTERVAL '2 days'),
        -- Tx 4
        (ledger_tx4_b_id, tx4_id, wallet_b_id, 'DEBIT', 100.0000, 'PHP', 750.0000, 650.0000, NOW() - INTERVAL '1 day'),
        (ledger_tx4_a_id, tx4_id, wallet_a_id, 'CREDIT', 100.0000, 'PHP', 750.0000, 850.0000, NOW() - INTERVAL '1 day')
    ON CONFLICT (id) DO NOTHING;


    -- 4. INSERT PAYMENT GATEWAY WEBHOOKS
    INSERT INTO payment_gateway_webhooks (
        provider, event_type, event_id, payload, processed, processed_at, received_at
    ) VALUES
        (
            'XENDIT', 'charge.succeeded', 'evt_xendit_001',
            '{"id": "GW-PAY-9901", "amount": 1000, "status": "PAID"}'::jsonb,
            TRUE, NOW() - INTERVAL '4 days', NOW() - INTERVAL '4 days'
        ),
        (
            'MAYA', 'payment.success', 'evt_maya_001',
            '{"id": "GW-PAY-9902", "amount": 500, "status": "SUCCESS"}'::jsonb,
            TRUE, NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days'
        )
    ON CONFLICT (provider, event_id) DO NOTHING;


    -- 5. INSERT BALANCE SNAPSHOTS
    INSERT INTO balance_snapshots (id, wallet_id, snapshot_date, balance, currency, created_at)
    VALUES
        (snap1_id, wallet_a_id, CURRENT_DATE - INTERVAL '3 days', 750.0000, 'PHP', NOW() - INTERVAL '3 days'),
        (snap2_id, wallet_b_id, CURRENT_DATE - INTERVAL '3 days', 250.0000, 'PHP', NOW() - INTERVAL '3 days'),
        (snap3_id, wallet_a_id, CURRENT_DATE - INTERVAL '1 day', 850.0000, 'PHP', NOW() - INTERVAL '1 day'),
        (snap4_id, wallet_b_id, CURRENT_DATE - INTERVAL '1 day', 650.0000, 'PHP', NOW() - INTERVAL '1 day')
    ON CONFLICT (wallet_id, snapshot_date) DO NOTHING;

END $$;