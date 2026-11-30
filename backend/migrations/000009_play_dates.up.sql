CREATE TABLE IF NOT EXISTS play_dates (
    play_date DATE PRIMARY KEY,
    note TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
