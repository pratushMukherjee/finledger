-- FinLedger Seed Data

-- ============================================================
-- ADMIN USER (password: admin123)
-- BCrypt hash of "admin123"
-- ============================================================
INSERT INTO app_user (id, username, password_hash, full_name, role, created_at)
VALUES (1, 'admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'System Administrator', 'ADMIN', CURRENT_TIMESTAMP);

-- ============================================================
-- ACCOUNTS
-- ============================================================
INSERT INTO account (id, account_number, account_type, holder_name, balance, status, created_at)
VALUES (1, 'FIN-10001-0001', 'CHECKING', 'Alice Johnson', 15420.5000, 'ACTIVE', TIMESTAMP '2024-01-15 09:00:00');

INSERT INTO account (id, account_number, account_type, holder_name, balance, status, created_at)
VALUES (2, 'FIN-10002-0002', 'SAVINGS', 'Bob Williams', 52380.7500, 'ACTIVE', TIMESTAMP '2024-01-20 10:30:00');

INSERT INTO account (id, account_number, account_type, holder_name, balance, status, created_at)
VALUES (3, 'FIN-10003-0003', 'CHECKING', 'Carol Martinez', 8750.2000, 'ACTIVE', TIMESTAMP '2024-02-01 14:00:00');

INSERT INTO account (id, account_number, account_type, holder_name, balance, status, created_at)
VALUES (4, 'FIN-10004-0004', 'CREDIT', 'David Chen', 3200.0000, 'ACTIVE', TIMESTAMP '2024-02-10 11:15:00');

INSERT INTO account (id, account_number, account_type, holder_name, balance, status, created_at)
VALUES (5, 'FIN-10005-0005', 'SAVINGS', 'Eva Thompson', 98100.0000, 'FROZEN', TIMESTAMP '2024-03-01 08:45:00');

-- ============================================================
-- TRANSACTIONS (50 transactions across accounts)
-- ============================================================

-- Account 1: Alice Johnson — CHECKING
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (1, 1, 'CREDIT', 5000.0000, 'Direct deposit — payroll', 'INCOME', 'TXN-20240115-000001', 'ACH', 'RECONCILED', TIMESTAMP '2024-01-15 09:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (2, 1, 'DEBIT', 120.5000, 'Electric bill payment', 'UTILITIES', 'TXN-20240118-000002', 'ONLINE', 'RECONCILED', TIMESTAMP '2024-01-18 14:30:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (3, 1, 'DEBIT', 85.0000, 'Grocery store purchase', 'FOOD', 'TXN-20240120-000003', 'MOBILE', 'RECONCILED', TIMESTAMP '2024-01-20 11:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (4, 1, 'DEBIT', 250.0000, 'ATM withdrawal', 'CASH', 'TXN-20240122-000004', 'ATM', 'POSTED', TIMESTAMP '2024-01-22 16:45:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (5, 1, 'CREDIT', 5000.0000, 'Direct deposit — payroll', 'INCOME', 'TXN-20240201-000005', 'ACH', 'POSTED', TIMESTAMP '2024-02-01 09:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (6, 1, 'DEBIT', 45.0000, 'Internet subscription', 'UTILITIES', 'TXN-20240205-000006', 'ONLINE', 'POSTED', TIMESTAMP '2024-02-05 10:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (7, 1, 'DEBIT', 320.0000, 'Car insurance', 'INSURANCE', 'TXN-20240210-000007', 'ACH', 'POSTED', TIMESTAMP '2024-02-10 08:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (8, 1, 'CREDIT', 150.0000, 'Refund — returned item', 'REFUND', 'TXN-20240212-000008', 'ONLINE', 'POSTED', TIMESTAMP '2024-02-12 13:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (9, 1, 'DEBIT', 1200.0000, 'Rent payment', 'HOUSING', 'TXN-20240215-000009', 'WIRE', 'PENDING', TIMESTAMP '2024-02-15 09:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (10, 1, 'DEBIT', 75.0000, 'Gas station', 'TRANSPORTATION', 'TXN-20240218-000010', 'MOBILE', 'PENDING', TIMESTAMP '2024-02-18 17:30:00');

-- Account 2: Bob Williams — SAVINGS
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (11, 2, 'CREDIT', 10000.0000, 'Initial deposit', 'DEPOSIT', 'TXN-20240120-000011', 'BRANCH', 'RECONCILED', TIMESTAMP '2024-01-20 10:30:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (12, 2, 'CREDIT', 5000.0000, 'Transfer from checking', 'TRANSFER', 'TXN-20240125-000012', 'ONLINE', 'RECONCILED', TIMESTAMP '2024-01-25 14:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (13, 2, 'DEBIT', 2000.0000, 'Investment withdrawal', 'INVESTMENT', 'TXN-20240201-000013', 'ONLINE', 'POSTED', TIMESTAMP '2024-02-01 11:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (14, 2, 'CREDIT', 25000.0000, 'Bonus deposit', 'INCOME', 'TXN-20240215-000014', 'ACH', 'POSTED', TIMESTAMP '2024-02-15 09:30:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (15, 2, 'CREDIT', 3000.0000, 'Tax refund', 'INCOME', 'TXN-20240301-000015', 'ACH', 'POSTED', TIMESTAMP '2024-03-01 10:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (16, 2, 'DEBIT', 500.0000, 'Emergency fund withdrawal', 'CASH', 'TXN-20240305-000016', 'ATM', 'POSTED', TIMESTAMP '2024-03-05 15:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (17, 2, 'CREDIT', 8000.0000, 'Freelance payment', 'INCOME', 'TXN-20240310-000017', 'WIRE', 'PENDING', TIMESTAMP '2024-03-10 12:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (18, 2, 'DEBIT', 1500.0000, 'Medical expenses', 'HEALTHCARE', 'TXN-20240312-000018', 'ONLINE', 'PENDING', TIMESTAMP '2024-03-12 09:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (19, 2, 'CREDIT', 2000.0000, 'Monthly savings transfer', 'TRANSFER', 'TXN-20240315-000019', 'ACH', 'PENDING', TIMESTAMP '2024-03-15 08:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (20, 2, 'DEBIT', 750.0000, 'Home repair supplies', 'HOME', 'TXN-20240318-000020', 'MOBILE', 'PENDING', TIMESTAMP '2024-03-18 14:00:00');

-- Account 3: Carol Martinez — CHECKING
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (21, 3, 'CREDIT', 3500.0000, 'Direct deposit — payroll', 'INCOME', 'TXN-20240201-000021', 'ACH', 'RECONCILED', TIMESTAMP '2024-02-01 09:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (22, 3, 'DEBIT', 200.0000, 'Phone bill', 'UTILITIES', 'TXN-20240203-000022', 'ONLINE', 'RECONCILED', TIMESTAMP '2024-02-03 10:30:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (23, 3, 'DEBIT', 65.0000, 'Restaurant dinner', 'FOOD', 'TXN-20240205-000023', 'MOBILE', 'POSTED', TIMESTAMP '2024-02-05 19:30:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (24, 3, 'DEBIT', 150.0000, 'Gym membership', 'HEALTH', 'TXN-20240210-000024', 'ONLINE', 'POSTED', TIMESTAMP '2024-02-10 08:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (25, 3, 'CREDIT', 3500.0000, 'Direct deposit — payroll', 'INCOME', 'TXN-20240301-000025', 'ACH', 'POSTED', TIMESTAMP '2024-03-01 09:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (26, 3, 'DEBIT', 500.0000, 'Credit card payment', 'BILLS', 'TXN-20240305-000026', 'ONLINE', 'POSTED', TIMESTAMP '2024-03-05 12:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (27, 3, 'DEBIT', 180.0000, 'Clothing purchase', 'SHOPPING', 'TXN-20240308-000027', 'MOBILE', 'PENDING', TIMESTAMP '2024-03-08 15:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (28, 3, 'CREDIT', 250.0000, 'Side gig payment', 'INCOME', 'TXN-20240310-000028', 'ACH', 'PENDING', TIMESTAMP '2024-03-10 10:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (29, 3, 'DEBIT', 95.0000, 'Streaming subscriptions', 'ENTERTAINMENT', 'TXN-20240312-000029', 'ONLINE', 'PENDING', TIMESTAMP '2024-03-12 08:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (30, 3, 'DEBIT', 400.0000, 'Auto repair', 'TRANSPORTATION', 'TXN-20240315-000030', 'BRANCH', 'PENDING', TIMESTAMP '2024-03-15 11:00:00');

-- Account 4: David Chen — CREDIT
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (31, 4, 'DEBIT', 800.0000, 'Electronics purchase', 'SHOPPING', 'TXN-20240210-000031', 'ONLINE', 'POSTED', TIMESTAMP '2024-02-10 16:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (32, 4, 'DEBIT', 150.0000, 'Software subscription', 'TECHNOLOGY', 'TXN-20240215-000032', 'ONLINE', 'POSTED', TIMESTAMP '2024-02-15 09:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (33, 4, 'CREDIT', 500.0000, 'Payment received', 'PAYMENT', 'TXN-20240220-000033', 'ONLINE', 'POSTED', TIMESTAMP '2024-02-20 14:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (34, 4, 'DEBIT', 320.0000, 'Travel booking', 'TRAVEL', 'TXN-20240225-000034', 'ONLINE', 'POSTED', TIMESTAMP '2024-02-25 11:30:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (35, 4, 'DEBIT', 200.0000, 'Office supplies', 'SUPPLIES', 'TXN-20240301-000035', 'MOBILE', 'POSTED', TIMESTAMP '2024-03-01 10:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (36, 4, 'CREDIT', 1000.0000, 'Monthly payment', 'PAYMENT', 'TXN-20240305-000036', 'ACH', 'POSTED', TIMESTAMP '2024-03-05 09:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (37, 4, 'DEBIT', 75.0000, 'Book order', 'EDUCATION', 'TXN-20240308-000037', 'ONLINE', 'PENDING', TIMESTAMP '2024-03-08 13:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (38, 4, 'DEBIT', 450.0000, 'Conference registration', 'EDUCATION', 'TXN-20240310-000038', 'ONLINE', 'PENDING', TIMESTAMP '2024-03-10 09:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (39, 4, 'DEBIT', 180.0000, 'Dining — business meeting', 'FOOD', 'TXN-20240312-000039', 'MOBILE', 'PENDING', TIMESTAMP '2024-03-12 19:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (40, 4, 'CREDIT', 200.0000, 'Rewards cashback', 'REWARDS', 'TXN-20240315-000040', 'ONLINE', 'PENDING', TIMESTAMP '2024-03-15 08:00:00');

-- Account 5: Eva Thompson — SAVINGS (FROZEN)
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (41, 5, 'CREDIT', 50000.0000, 'Wire transfer — inheritance', 'INCOME', 'TXN-20240301-000041', 'WIRE', 'RECONCILED', TIMESTAMP '2024-03-01 08:45:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (42, 5, 'CREDIT', 25000.0000, 'Investment return', 'INVESTMENT', 'TXN-20240302-000042', 'ACH', 'RECONCILED', TIMESTAMP '2024-03-02 10:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (43, 5, 'CREDIT', 15000.0000, 'Property sale proceeds', 'INCOME', 'TXN-20240303-000043', 'WIRE', 'POSTED', TIMESTAMP '2024-03-03 11:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (44, 5, 'DEBIT', 2500.0000, 'Tax payment', 'TAX', 'TXN-20240305-000044', 'ACH', 'POSTED', TIMESTAMP '2024-03-05 09:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (45, 5, 'CREDIT', 10000.0000, 'Dividend payment', 'INVESTMENT', 'TXN-20240308-000045', 'ACH', 'POSTED', TIMESTAMP '2024-03-08 10:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (46, 5, 'DEBIT', 1000.0000, 'Charity donation', 'DONATION', 'TXN-20240310-000046', 'ONLINE', 'POSTED', TIMESTAMP '2024-03-10 14:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (47, 5, 'CREDIT', 5000.0000, 'Consulting fee', 'INCOME', 'TXN-20240312-000047', 'WIRE', 'PENDING', TIMESTAMP '2024-03-12 09:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (48, 5, 'DEBIT', 3000.0000, 'Legal fees', 'LEGAL', 'TXN-20240314-000048', 'WIRE', 'PENDING', TIMESTAMP '2024-03-14 11:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (49, 5, 'DEBIT', 500.0000, 'Account maintenance fee', 'FEES', 'TXN-20240315-000049', 'BRANCH', 'DISPUTED', TIMESTAMP '2024-03-15 08:00:00');
INSERT INTO transaction (id, account_id, transaction_type, amount, description, category, reference_number, channel, status, posted_at)
VALUES (50, 5, 'CREDIT', 100.0000, 'Interest earned', 'INTEREST', 'TXN-20240316-000050', 'ONLINE', 'PENDING', TIMESTAMP '2024-03-16 10:00:00');

-- ============================================================
-- RECONCILIATION REPORT
-- ============================================================
INSERT INTO reconciliation_report (id, period_start, period_end, total_matched, total_unmatched, discrepancy_amount, status, generated_at)
VALUES (1, TIMESTAMP '2024-01-01 00:00:00', TIMESTAMP '2024-01-31 23:59:59', 8, 2, 0.0000, 'APPROVED', TIMESTAMP '2024-02-01 02:00:00');
