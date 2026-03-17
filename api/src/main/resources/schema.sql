-- FinLedger Schema — Oracle-compatible DDL (runs on H2 MODE=Oracle)

-- ============================================================
-- SEQUENCES
-- ============================================================
CREATE SEQUENCE IF NOT EXISTS user_seq START WITH 100 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS account_seq START WITH 100 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS transaction_seq START WITH 100 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS recon_seq START WITH 100 INCREMENT BY 1;
CREATE SEQUENCE IF NOT EXISTS audit_seq START WITH 100 INCREMENT BY 1;

-- ============================================================
-- APP_USER
-- ============================================================
CREATE TABLE IF NOT EXISTS app_user (
    id              NUMBER(19)      DEFAULT user_seq.NEXTVAL PRIMARY KEY,
    username        VARCHAR2(50)    NOT NULL UNIQUE,
    password_hash   VARCHAR2(255)   NOT NULL,
    full_name       VARCHAR2(100)   NOT NULL,
    role            VARCHAR2(20)    NOT NULL,
    created_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- ACCOUNT
-- ============================================================
CREATE TABLE IF NOT EXISTS account (
    id              NUMBER(19)      DEFAULT account_seq.NEXTVAL PRIMARY KEY,
    account_number  VARCHAR2(20)    NOT NULL UNIQUE,
    account_type    VARCHAR2(20)    NOT NULL,
    holder_name     VARCHAR2(100)   NOT NULL,
    balance         NUMBER(19,4)    DEFAULT 0 NOT NULL,
    status          VARCHAR2(20)    DEFAULT 'ACTIVE' NOT NULL,
    created_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_account_status ON account(status);
CREATE INDEX IF NOT EXISTS idx_account_type ON account(account_type);

-- ============================================================
-- TRANSACTION
-- ============================================================
CREATE TABLE IF NOT EXISTS transaction (
    id                  NUMBER(19)      DEFAULT transaction_seq.NEXTVAL PRIMARY KEY,
    account_id          NUMBER(19)      NOT NULL,
    transaction_type    VARCHAR2(10)    NOT NULL,
    amount              NUMBER(19,4)    NOT NULL,
    description         VARCHAR2(255),
    category            VARCHAR2(50),
    reference_number    VARCHAR2(30)    NOT NULL UNIQUE,
    channel             VARCHAR2(20)    NOT NULL,
    status              VARCHAR2(20)    DEFAULT 'PENDING' NOT NULL,
    posted_at           TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    reconciled_at       TIMESTAMP,
    CONSTRAINT fk_txn_account FOREIGN KEY (account_id) REFERENCES account(id)
);

CREATE INDEX IF NOT EXISTS idx_txn_account ON transaction(account_id);
CREATE INDEX IF NOT EXISTS idx_txn_status ON transaction(status);
CREATE INDEX IF NOT EXISTS idx_txn_posted ON transaction(posted_at);
CREATE INDEX IF NOT EXISTS idx_txn_channel ON transaction(channel);
CREATE INDEX IF NOT EXISTS idx_txn_ref ON transaction(reference_number);

-- ============================================================
-- RECONCILIATION_REPORT
-- ============================================================
CREATE TABLE IF NOT EXISTS reconciliation_report (
    id                  NUMBER(19)      DEFAULT recon_seq.NEXTVAL PRIMARY KEY,
    period_start        TIMESTAMP       NOT NULL,
    period_end          TIMESTAMP       NOT NULL,
    total_matched       NUMBER(10)      DEFAULT 0,
    total_unmatched     NUMBER(10)      DEFAULT 0,
    discrepancy_amount  NUMBER(19,4)    DEFAULT 0,
    status              VARCHAR2(20)    DEFAULT 'GENERATED' NOT NULL,
    generated_at        TIMESTAMP       DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================
-- AUDIT_LOG
-- ============================================================
CREATE TABLE IF NOT EXISTS audit_log (
    id              NUMBER(19)      DEFAULT audit_seq.NEXTVAL PRIMARY KEY,
    username        VARCHAR2(50)    NOT NULL,
    action          VARCHAR2(50)    NOT NULL,
    entity          VARCHAR2(50)    NOT NULL,
    entity_id       NUMBER(19),
    details         VARCHAR2(1000),
    created_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_audit_user ON audit_log(username);
CREATE INDEX IF NOT EXISTS idx_audit_entity ON audit_log(entity);
CREATE INDEX IF NOT EXISTS idx_audit_created ON audit_log(created_at);
