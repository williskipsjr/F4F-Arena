ALTER TABLE matches
    DROP COLUMN IF EXISTS score_updated_at,
    DROP COLUMN IF EXISTS score_updated_by;

ALTER TABLE teams
    DROP COLUMN IF EXISTS score;
