-- Flyway Schema Migration V4: Enterprise Features (Reconciliation, Interest, Compliance Holds, Webhooks, FX Spreads)

-- 1. Add Spread Percentage to Exchange Rates
ALTER TABLE exchange_rates ADD COLUMN spread_percentage NUMERIC(5, 4) NOT NULL DEFAULT 0.0050;

-- 2. Reconciliation Audit Logs Table
CREATE TABLE reconciliation_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    status VARCHAR(32) NOT NULL, -- BALANCED, IMBALANCE_DETECTED
    total_debits NUMERIC(19, 4) NOT NULL,
    total_credits NUMERIC(19, 4) NOT NULL,
    discrepancy_amount NUMERIC(19, 4) NOT NULL,
    details TEXT,
    checked_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 3. Compliance Holds Table (High-Value Fraud Transfers)
CREATE TABLE compliance_holds (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    saga_id VARCHAR(64) NOT NULL,
    source_account_id UUID NOT NULL,
    target_account_id UUID NOT NULL,
    amount NUMERIC(19, 4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    risk_reason VARCHAR(255) NOT NULL,
    status VARCHAR(32) NOT NULL, -- PENDING_APPROVAL, APPROVED, REJECTED
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP WITH TIME ZONE
);

-- 4. Daily Interest Accruals Table
CREATE TABLE interest_accruals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id UUID NOT NULL REFERENCES accounts(id),
    account_number VARCHAR(64) NOT NULL,
    balance_amount NUMERIC(19, 4) NOT NULL,
    interest_earned NUMERIC(19, 4) NOT NULL,
    apy_rate NUMERIC(5, 4) NOT NULL,
    posted_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 5. Webhook Subscriptions Table
CREATE TABLE webhook_subscriptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    url VARCHAR(255) NOT NULL,
    event_types VARCHAR(255) NOT NULL, -- SAGA_COMPLETED,SAGA_REVERTED,COMPLIANCE_HOLD
    secret VARCHAR(64) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Seed Bank Interest Expense Account
INSERT INTO accounts (id, account_number, holder_name, type, currency, region, balance, reserved_balance, status, version) VALUES
    ('88888888-8888-8888-8888-888888888801', 'ACC-EXP-8001', 'Bank Interest Expense Pool', 'EXPENSE', 'USD', 'GLOBAL', 1000000.0000, 0.0000, 'ACTIVE', 0)
ON CONFLICT (account_number) DO NOTHING;
