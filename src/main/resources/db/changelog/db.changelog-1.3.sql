--liquibase formatted sql

--changeset userdetail:1.3.0
--comment: Seed one payment method per type for user nx036@gmail.com (skip if already exists)

-- CARD (Visa)
INSERT INTO user_payment_methods (id, user_id, type, label, last4, brand, expiry_month, expiry_year, is_default, created_at, updated_at)
VALUES ('a1b2c3d4-0001-4000-8000-000000000001', 'nx036@gmail.com', 'CARD',
        'Visa Personal', '4242', 'visa', 12, 2028, TRUE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- CARD (Mastercard)
INSERT INTO user_payment_methods (id, user_id, type, label, last4, brand, expiry_month, expiry_year, is_default, created_at, updated_at)
VALUES ('a1b2c3d4-0002-4000-8000-000000000002', 'nx036@gmail.com', 'CARD',
        'Mastercard Trabajo', '8910', 'mastercard', 6, 2029, FALSE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- PAYPAL
INSERT INTO user_payment_methods (id, user_id, type, label, paypal_email, is_default, created_at, updated_at)
VALUES ('a1b2c3d4-0003-4000-8000-000000000003', 'nx036@gmail.com', 'PAYPAL',
        'PayPal Personal', 'nx036@gmail.com', FALSE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- USDT (TRC-20)
INSERT INTO user_payment_methods (id, user_id, type, label, wallet_address, is_default, created_at, updated_at)
VALUES ('a1b2c3d4-0004-4000-8000-000000000004', 'nx036@gmail.com', 'USDT',
        'USDT Wallet - TRC20', 'TXyz1234567890abcdefghijklmnopqrs', FALSE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- BTC
INSERT INTO user_payment_methods (id, user_id, type, label, wallet_address, is_default, created_at, updated_at)
VALUES ('a1b2c3d4-0005-4000-8000-000000000005', 'nx036@gmail.com', 'BTC',
        'Bitcoin Wallet', 'bc1qxy2kgdygjrsqtzq2n0yrf2493p83kkfjhx0wlh', FALSE, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;
