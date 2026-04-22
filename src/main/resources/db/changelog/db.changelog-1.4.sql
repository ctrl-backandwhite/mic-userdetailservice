--liquibase formatted sql

--changeset userdetail:1.4.0
--comment: Add stripe_payment_method_id column to user_payment_methods to persist Stripe PaymentMethod tokens (pm_xxx) for saved CARD payment methods.
ALTER TABLE user_payment_methods
    ADD COLUMN IF NOT EXISTS stripe_payment_method_id VARCHAR(64);
