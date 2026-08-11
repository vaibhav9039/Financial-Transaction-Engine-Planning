-- Flyway Schema Migration V1: Double-Entry Bookkeeping Ledger & Saga Engine

CREATE TABLE accounts (
    id UUID PRIMARY KEY,
    account_number VARCHAR(64) NOT NULL UNIQUE,
    holder_name VARCHAR(128) NOT NULL,
    type VARCHAR(32) NOT NULL, -- ASSET, LIABILITY, EQUITY, REVENUE, EXPENSE
    currency VARCHAR(3) NOT NULL, -- USD, EUR, GBP, INR
    balance NUMERIC(19, 4) NOT NULL DEFAULT 0.0000,
    reserved_balance NUMERIC(19, 4) NOT NULL DEFAULT 0.0000,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE journal_entries (
    id UUID PRIMARY KEY,
    transaction_id VARCHAR(64) NOT NULL UNIQUE,
    idempotency_key VARCHAR(128) NOT NULL UNIQUE,
    description TEXT NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'POSTED', -- PENDING, POSTED, REVERTED
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE postings (
    id UUID PRIMARY KEY,
    journal_entry_id UUID NOT NULL REFERENCES journal_entries(id) ON DELETE CASCADE,
    account_id UUID NOT NULL REFERENCES accounts(id),
    posting_type VARCHAR(8) NOT NULL, -- DEBIT, CREDIT
    amount NUMERIC(19, 4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE exchange_rates (
    id UUID PRIMARY KEY,
    from_currency VARCHAR(3) NOT NULL,
    to_currency VARCHAR(3) NOT NULL,
    rate NUMERIC(19, 6) NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_exchange_rate UNIQUE(from_currency, to_currency)
);

CREATE TABLE saga_instances (
    id UUID PRIMARY KEY,
    saga_id VARCHAR(64) NOT NULL UNIQUE,
    transaction_id VARCHAR(64) NOT NULL,
    idempotency_key VARCHAR(128) NOT NULL,
    current_state VARCHAR(64) NOT NULL,
    source_account_id UUID,
    target_account_id UUID,
    source_amount NUMERIC(19, 4) NOT NULL,
    source_currency VARCHAR(3) NOT NULL,
    target_amount NUMERIC(19, 4) NOT NULL,
    target_currency VARCHAR(3) NOT NULL,
    failure_reason TEXT,
    simulate_failure_step VARCHAR(64),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_postings_journal_entry ON postings(journal_entry_id);
CREATE INDEX idx_postings_account ON postings(account_id);
CREATE INDEX idx_accounts_number ON accounts(account_number);
CREATE INDEX idx_saga_transaction ON saga_instances(transaction_id);

-- Seed Exchange Rates
INSERT INTO exchange_rates (id, from_currency, to_currency, rate) VALUES
    ('11111111-1111-1111-1111-111111111101', 'USD', 'USD', 1.000000),
    ('11111111-1111-1111-1111-111111111102', 'USD', 'EUR', 0.920000),
    ('11111111-1111-1111-1111-111111111103', 'USD', 'GBP', 0.790000),
    ('11111111-1111-1111-1111-111111111104', 'USD', 'INR', 83.250000),
    ('11111111-1111-1111-1111-111111111105', 'EUR', 'USD', 1.086957),
    ('11111111-1111-1111-1111-111111111106', 'EUR', 'EUR', 1.000000),
    ('11111111-1111-1111-1111-111111111107', 'GBP', 'USD', 1.265823),
    ('11111111-1111-1111-1111-111111111108', 'GBP', 'GBP', 1.000000),
    ('11111111-1111-1111-1111-111111111109', 'INR', 'USD', 0.012012),
    ('11111111-1111-1111-1111-111111111110', 'INR', 'INR', 1.000000);

-- Seed Initial Accounts
INSERT INTO accounts (id, account_number, holder_name, type, currency, balance, reserved_balance, status) VALUES
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11', 'ACC-USD-1001', 'Alice Johnson', 'ASSET', 'USD', 5000.0000, 0.0000, 'ACTIVE'),
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a22', 'ACC-EUR-2002', 'Bob Smith', 'ASSET', 'EUR', 3500.0000, 0.0000, 'ACTIVE'),
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a33', 'ACC-GBP-3003', 'Charlie Davis', 'ASSET', 'GBP', 2800.0000, 0.0000, 'ACTIVE'),
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a44', 'ACC-INR-4004', 'Deepa Patel', 'ASSET', 'INR', 250000.0000, 0.0000, 'ACTIVE'),
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a55', 'ACC-REV-9001', 'System Revenue', 'REVENUE', 'USD', 10000.0000, 0.0000, 'ACTIVE'),
    ('a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a66', 'ACC-FX-9002', 'FX Clearing House', 'EQUITY', 'USD', 50000.0000, 0.0000, 'ACTIVE');
