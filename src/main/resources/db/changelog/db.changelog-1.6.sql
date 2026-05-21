-- ╔══════════════════════════════════════════════════════════════════╗
-- ║  Enforce unique nickname + document number on user profiles      ║
-- ║                                                                  ║
-- ║  Two customers sharing the same nickname clash on @-mentions,    ║
-- ║  loyalty leaderboards and any URL slug derived from the handle.  ║
-- ║  Two customers sharing the same identity-document number is a    ║
-- ║  compliance red flag (KYC, tax reporting, returns gating).       ║
-- ║                                                                  ║
-- ║  Both are partial unique indexes so the bulk of social-login     ║
-- ║  signups (no nick / no document) keep working without a unique   ║
-- ║  collision on empty values.                                      ║
-- ╚══════════════════════════════════════════════════════════════════╝

CREATE UNIQUE INDEX IF NOT EXISTS uq_user_profiles_nick_name
    ON user_profiles (nick_name)
    WHERE nick_name IS NOT NULL AND nick_name <> '';

CREATE UNIQUE INDEX IF NOT EXISTS uq_user_profiles_document_number
    ON user_profiles (document_number)
    WHERE document_number IS NOT NULL AND document_number <> '';
