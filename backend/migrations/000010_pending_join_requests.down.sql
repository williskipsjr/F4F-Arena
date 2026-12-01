ALTER TABLE player_accounts
    DROP COLUMN IF EXISTS accepted_notified,
    DROP COLUMN IF EXISTS approval_status;
