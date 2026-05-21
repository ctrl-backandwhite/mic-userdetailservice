-- ╔══════════════════════════════════════════════════════════════════╗
-- ║  Enforce unique phone numbers on user profiles                   ║
-- ║                                                                  ║
-- ║  Two customers sharing the same phone number break our SMS-based ║
-- ║  flows (order updates, OTP verification) and create ambiguity    ║
-- ║  for support staff looking up an account by phone. Enforce the   ║
-- ║  constraint as a *partial* unique index so empty / null phones   ║
-- ║  (the bulk of social-login signups) are still allowed.           ║
-- ╚══════════════════════════════════════════════════════════════════╝

CREATE UNIQUE INDEX IF NOT EXISTS uq_user_profiles_phone
    ON user_profiles (phone)
    WHERE phone IS NOT NULL AND phone <> '';
