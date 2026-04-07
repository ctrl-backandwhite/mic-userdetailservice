--liquibase formatted sql

--changeset userdetail:1.0.0
--comment: Create user_profiles table
CREATE TABLE user_profiles (
    id              VARCHAR(64)  NOT NULL PRIMARY KEY,
    user_id         VARCHAR(64)  NOT NULL UNIQUE,
    phone           VARCHAR(20),
    birth_date      DATE,
    document_type   VARCHAR(20),
    document_number VARCHAR(50),
    avatar_url      VARCHAR(500),
    loyalty_points  INTEGER      DEFAULT 0,
    member_since    TIMESTAMP WITH TIME ZONE,
    created_by      VARCHAR(255),
    updated_by      VARCHAR(255),
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_user_profiles_user_id ON user_profiles(user_id);

--changeset userdetail:1.0.1
--comment: Create user_addresses table
CREATE TABLE user_addresses (
    id              VARCHAR(64)  NOT NULL PRIMARY KEY,
    user_id         VARCHAR(64)  NOT NULL,
    label           VARCHAR(100),
    type            VARCHAR(20)  NOT NULL DEFAULT 'HOME',
    line1           VARCHAR(255) NOT NULL,
    line2           VARCHAR(255),
    city            VARCHAR(100) NOT NULL,
    state           VARCHAR(100),
    postal_code     VARCHAR(20)  NOT NULL,
    country         VARCHAR(100) NOT NULL,
    phone           VARCHAR(20),
    is_default      BOOLEAN      DEFAULT FALSE,
    store_id        VARCHAR(64),
    pickup_point_id VARCHAR(64),
    created_by      VARCHAR(255),
    updated_by      VARCHAR(255),
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_user_addresses_user_id ON user_addresses(user_id);

--changeset userdetail:1.0.2
--comment: Create user_payment_methods table
CREATE TABLE user_payment_methods (
    id              VARCHAR(64)  NOT NULL PRIMARY KEY,
    user_id         VARCHAR(64)  NOT NULL,
    type            VARCHAR(20)  NOT NULL,
    label           VARCHAR(100),
    last4           VARCHAR(4),
    brand           VARCHAR(20),
    expiry_month    INTEGER,
    expiry_year     INTEGER,
    paypal_email    VARCHAR(255),
    wallet_address  VARCHAR(255),
    is_default      BOOLEAN      DEFAULT FALSE,
    created_by      VARCHAR(255),
    updated_by      VARCHAR(255),
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_user_payment_methods_user_id ON user_payment_methods(user_id);

--changeset userdetail:1.0.3
--comment: Create user_favorites table
CREATE TABLE user_favorites (
    id              VARCHAR(64)  NOT NULL PRIMARY KEY,
    user_id         VARCHAR(64)  NOT NULL,
    product_id      VARCHAR(64)  NOT NULL,
    created_by      VARCHAR(255),
    updated_by      VARCHAR(255),
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    UNIQUE(user_id, product_id)
);

CREATE INDEX idx_user_favorites_user_id ON user_favorites(user_id);
CREATE INDEX idx_user_favorites_product_id ON user_favorites(product_id);

--changeset userdetail:1.0.4
--comment: Create user_notification_prefs table
CREATE TABLE user_notification_prefs (
    id              VARCHAR(64)  NOT NULL PRIMARY KEY,
    user_id         VARCHAR(64)  NOT NULL UNIQUE,
    email_orders    BOOLEAN      DEFAULT TRUE,
    email_promos    BOOLEAN      DEFAULT FALSE,
    sms_orders      BOOLEAN      DEFAULT FALSE,
    sms_promos      BOOLEAN      DEFAULT FALSE,
    created_by      VARCHAR(255),
    updated_by      VARCHAR(255),
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX idx_user_notification_prefs_user_id ON user_notification_prefs(user_id);
