-- Fix cash_account schema (move from netting to public as per entity)
DROP TABLE IF EXISTS netting.cash_account CASCADE;

CREATE TABLE public.cash_account (
    account_id      VARCHAR(255) NOT NULL,
    owner_type      VARCHAR(50) NOT NULL CHECK (owner_type IN ('NSECE', 'FUND_HOUSE', 'DISTRIBUTOR')),
    owner_id        VARCHAR(255) NOT NULL,
    balance         NUMERIC(18,2) NOT NULL DEFAULT 0.00
);

-- Create missing settlement tables (already exist but ensuring consistency)
CREATE TABLE IF NOT EXISTS public.settlement_receipt (
    receipt_id      BIGSERIAL PRIMARY KEY,
    parent_id       VARCHAR(50) NOT NULL CHECK (parent_id IN ('NSECE', 'FUND_HOUSE', 'DISTRIBUTOR')),
    distributor_id  VARCHAR(100),
    nsece_id        BIGINT,
    fund_house_id   VARCHAR(100),
    amount          NUMERIC(18,2) NOT NULL,
    netted_id       BIGINT
);

CREATE TABLE IF NOT EXISTS public.settlement_ledger (
    ledger_id       BIGSERIAL PRIMARY KEY,
    receipt_id      BIGINT NOT NULL,
    debit_account   BIGINT NOT NULL,
    credit_account  BIGINT NOT NULL,
    amount          NUMERIC(18,2) NOT NULL,
    CONSTRAINT fk_ledger_receipt FOREIGN KEY (receipt_id) REFERENCES public.settlement_receipt (receipt_id)
);

CREATE TABLE IF NOT EXISTS public.settlement_date_control (
    settlement_date DATE PRIMARY KEY,
    status          VARCHAR(50) NOT NULL,
    updated_at      TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS public.se_exception_outbox (
    id      UUID PRIMARY KEY,
    payload TEXT NOT NULL,
    status  VARCHAR(50) NOT NULL
);

-- Create indexes
CREATE INDEX IF NOT EXISTS idx_cash_account_owner_id ON public.cash_account (owner_id);
CREATE INDEX IF NOT EXISTS idx_cash_account_owner_type ON public.cash_account (owner_type);
CREATE INDEX IF NOT EXISTS idx_settlement_ledger_receipt_id ON public.settlement_ledger (receipt_id);
CREATE INDEX IF NOT EXISTS idx_se_exception_outbox_status ON public.se_exception_outbox (status);
CREATE INDEX IF NOT EXISTS idx_settlement_date_control_status ON public.settlement_date_control (status);

-- V2__insert_default_cash_accounts.sql

-- NSE Cash Account
INSERT INTO cash_account (account_id, owner_type, owner_id, balance) 
VALUES ('100', 'NSECE', '100', 10000000.00);

-- Fund House Accounts
INSERT INTO cash_account (account_id, owner_type, owner_id, balance) 
VALUES ('0001', 'FUND_HOUSE', '0001', 5000000.00);

INSERT INTO cash_account (account_id, owner_type, owner_id, balance) 
VALUES ('0000', 'FUND_HOUSE', '0000', 5000000.00);

INSERT INTO cash_account (account_id, owner_type, owner_id, balance) 
VALUES ('0004', 'FUND_HOUSE', '0004', 5000000.00);

-- Distributor Accounts  
INSERT INTO cash_account (account_id, owner_type, owner_id, balance) 
VALUES ('2001', 'DISTRIBUTOR', '1', 3000000.00);

INSERT INTO cash_account (account_id, owner_type, owner_id, balance) 
VALUES ('2002', 'DISTRIBUTOR', '2', 3000000.00);

INSERT INTO cash_account (account_id, owner_type, owner_id, balance) 
VALUES ('2003', 'DISTRIBUTOR', '3', 3000000.00);
