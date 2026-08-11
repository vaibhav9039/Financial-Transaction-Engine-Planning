-- Flyway Schema Migration V3: Multi-Region Operator Management & Permissions

ALTER TABLE users ADD COLUMN region VARCHAR(32) NOT NULL DEFAULT 'GLOBAL';
ALTER TABLE users ADD COLUMN permissions TEXT NOT NULL DEFAULT 'EXECUTE_TRANSFERS,VIEW_REPORTS';

ALTER TABLE accounts ADD COLUMN region VARCHAR(32) NOT NULL DEFAULT 'US-EAST';

-- Update Account Regions
UPDATE accounts SET region = 'US-EAST' WHERE account_number LIKE 'ACC-USD%';
UPDATE accounts SET region = 'EU-WEST' WHERE account_number LIKE 'ACC-EUR%' OR account_number LIKE 'ACC-GBP%';
UPDATE accounts SET region = 'APAC-INDIA' WHERE account_number LIKE 'ACC-INR%';
UPDATE accounts SET region = 'GLOBAL' WHERE account_number LIKE 'ACC-REV%' OR account_number LIKE 'ACC-FX%';

-- Seed Regional Operator Demo Users (Password: Operator@123456)
INSERT INTO users (id, username, email, password_hash, role, region, permissions, enabled) VALUES
    ('99999999-9999-9999-9999-999999999903', 'us_operator', 'us_op@financialengine.com', '$2a$10$iC6xwRe/RKSIaL8WQdaJnOSAm14UgqyyRUHaqyj6sgrv8xKySWXBC', 'OPERATOR', 'US-EAST', 'EXECUTE_TRANSFERS,VIEW_REPORTS', true),
    ('99999999-9999-9999-9999-999999999904', 'eu_operator', 'eu_op@financialengine.com', '$2a$10$iC6xwRe/RKSIaL8WQdaJnOSAm14UgqyyRUHaqyj6sgrv8xKySWXBC', 'OPERATOR', 'EU-WEST', 'EXECUTE_TRANSFERS,VIEW_REPORTS', true),
    ('99999999-9999-9999-9999-999999999905', 'apac_operator', 'apac_op@financialengine.com', '$2a$10$iC6xwRe/RKSIaL8WQdaJnOSAm14UgqyyRUHaqyj6sgrv8xKySWXBC', 'OPERATOR', 'APAC-INDIA', 'EXECUTE_TRANSFERS,VIEW_REPORTS', true);
