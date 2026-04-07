--liquibase formatted sql

--changeset userdetail:1.1.0
--comment: Add identity fields and sync flag to user_profiles
ALTER TABLE user_profiles ADD COLUMN IF NOT EXISTS first_name      VARCHAR(100);
ALTER TABLE user_profiles ADD COLUMN IF NOT EXISTS last_name       VARCHAR(100);
ALTER TABLE user_profiles ADD COLUMN IF NOT EXISTS nick_name       VARCHAR(100);
ALTER TABLE user_profiles ADD COLUMN IF NOT EXISTS email           VARCHAR(255);
ALTER TABLE user_profiles ADD COLUMN IF NOT EXISTS profile_synced  BOOLEAN DEFAULT FALSE;
