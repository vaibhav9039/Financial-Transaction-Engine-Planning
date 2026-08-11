-- Flyway Schema Migration V2: Security, Users & Role-Based Access Control

CREATE TABLE users (
    id UUID PRIMARY KEY,
    username VARCHAR(64) NOT NULL UNIQUE,
    email VARCHAR(128) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(32) NOT NULL, -- SUPERADMIN, OPERATOR, AUDITOR, USER
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE journal_entries ADD COLUMN initiated_by VARCHAR(64);
ALTER TABLE saga_instances ADD COLUMN initiated_by VARCHAR(64);

-- Seed Initial Superadmin (Username: admin, Password: Admin@123456)
-- Seed Initial Operator (Username: operator, Password: Operator@123456)
INSERT INTO users (id, username, email, password_hash, role, enabled) VALUES
    ('99999999-9999-9999-9999-999999999901', 'admin', 'admin@financialengine.com', '$2a$10$Rx/DGahNuBmbQJzV3Y1XrOhXtFUPrWu1A/RxsIbz5dlpNACln44Mi', 'SUPERADMIN', true),
    ('99999999-9999-9999-9999-999999999902', 'operator', 'operator@financialengine.com', '$2a$10$iC6xwRe/RKSIaL8WQdaJnOSAm14UgqyyRUHaqyj6sgrv8xKySWXBC', 'OPERATOR', true);
