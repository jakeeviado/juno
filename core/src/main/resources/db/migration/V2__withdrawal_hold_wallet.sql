-- Escrow wallet that holds the funds reserved for pending withdrawals
-- (juno.withdrawal-hold-wallet-id in application.yml).
--
-- A withdrawal moves amount + fee from the user's wallet into this wallet the moment it is created,
-- and out of it again when the payout is confirmed or fails. Ledger entries reference wallets by
-- foreign key, so the row must exist before the first withdrawal.
--
-- Idempotent: an environment where this wallet already exists is left alone. The id is the default
-- in application.yml; if you override JUNO_WITHDRAWAL_HOLD_WALLET_ID, insert your own row instead.
INSERT INTO wallets (id, owner_id, type, currency, status)
VALUES ('00000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000000', 'ESCROW', 'PHP', 'ACTIVE')
ON CONFLICT (id) DO NOTHING;
