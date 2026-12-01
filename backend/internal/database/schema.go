package database

import (
	"context"
	"log"

	"github.com/jackc/pgx/v5/pgxpool"
)

// EnsureSchema idempotently applies recent additive tables/columns on startup
// so cloud deployments stay in sync even if standalone migrate wasn't re-run.
func EnsureSchema(ctx context.Context, pool *pgxpool.Pool) {
	if pool == nil {
		return
	}
	statements := []string{
		`CREATE TABLE IF NOT EXISTS play_dates (
			play_date DATE PRIMARY KEY,
			note TEXT,
			created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
		);`,
		`ALTER TABLE player_accounts
			ADD COLUMN IF NOT EXISTS approval_status TEXT NOT NULL DEFAULT 'APPROVED',
			ADD COLUMN IF NOT EXISTS accepted_notified BOOLEAN NOT NULL DEFAULT true;`,
		`ALTER TABLE teams
			ADD COLUMN IF NOT EXISTS score INT NOT NULL DEFAULT 0;`,
		`ALTER TABLE matches
			ADD COLUMN IF NOT EXISTS score_updated_by TEXT,
			ADD COLUMN IF NOT EXISTS score_updated_at TIMESTAMPTZ;`,
	}
	for _, stmt := range statements {
		if _, err := pool.Exec(ctx, stmt); err != nil {
			log.Printf("[F4F Arena] Warning: EnsureSchema statement failed: %v", err)
		}
	}
}
