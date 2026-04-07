--liquibase formatted sql

--changeset userdetail:1.2.0
--comment: Add order metrics columns to user_profiles for M-14
ALTER TABLE user_profiles ADD COLUMN IF NOT EXISTS total_orders    INTEGER          DEFAULT 0;
ALTER TABLE user_profiles ADD COLUMN IF NOT EXISTS total_spent     NUMERIC(12, 2)   DEFAULT 0;
ALTER TABLE user_profiles ADD COLUMN IF NOT EXISTS last_order_date TIMESTAMP WITH TIME ZONE;
