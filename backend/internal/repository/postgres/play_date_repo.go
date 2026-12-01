package postgres

import (
	"context"
	"fmt"
	"time"

	"github.com/jackc/pgx/v5/pgxpool"
)

type PlayDate struct {
	Date string  `json:"date"`
	Note *string `json:"note,omitempty"`
}

type PlayDateRepository struct {
	pool *pgxpool.Pool
}

func NewPlayDateRepository(pool *pgxpool.Pool) *PlayDateRepository {
	return &PlayDateRepository{pool: pool}
}

func (r *PlayDateRepository) ListUpcoming(ctx context.Context) ([]PlayDate, error) {
	rows, err := r.pool.Query(ctx, `
		SELECT to_char(play_date, 'YYYY-MM-DD'), note
		FROM play_dates
		WHERE play_date >= CURRENT_DATE - INTERVAL '14 days'
		ORDER BY play_date ASC
	`)
	if err != nil {
		return nil, fmt.Errorf("failed listing play dates: %w", err)
	}
	defer rows.Close()

	dates := make([]PlayDate, 0)
	for rows.Next() {
		var d PlayDate
		if err := rows.Scan(&d.Date, &d.Note); err != nil {
			return nil, err
		}
		dates = append(dates, d)
	}
	return dates, nil
}

func (r *PlayDateRepository) Toggle(ctx context.Context, dateStr string, note *string) (bool, []PlayDate, error) {
	parsed, err := time.Parse("2006-01-02", dateStr)
	if err != nil {
		return false, nil, fmt.Errorf("invalid date format, expected YYYY-MM-DD")
	}

	tag, err := r.pool.Exec(ctx, `DELETE FROM play_dates WHERE play_date = $1::date`, parsed.Format("2006-01-02"))
	if err != nil {
		return false, nil, fmt.Errorf("failed toggling play date: %w", err)
	}
	marked := false
	if tag.RowsAffected() == 0 {
		_, err = r.pool.Exec(ctx, `
			INSERT INTO play_dates (play_date, note) VALUES ($1::date, $2)
			ON CONFLICT (play_date) DO UPDATE SET note = EXCLUDED.note
		`, parsed.Format("2006-01-02"), note)
		if err != nil {
			return false, nil, fmt.Errorf("failed saving play date: %w", err)
		}
		marked = true
	}

	list, err := r.ListUpcoming(ctx)
	if err != nil {
		return marked, nil, err
	}
	return marked, list, nil
}

func (r *PlayDateRepository) SetDates(ctx context.Context, dates []string) ([]PlayDate, error) {
	tx, err := r.pool.Begin(ctx)
	if err != nil {
		return nil, fmt.Errorf("failed starting transaction: %w", err)
	}
	defer tx.Rollback(ctx)

	if _, err := tx.Exec(ctx, `DELETE FROM play_dates WHERE play_date >= CURRENT_DATE - INTERVAL '14 days'`); err != nil {
		return nil, fmt.Errorf("failed clearing play dates: %w", err)
	}
	for _, d := range dates {
		parsed, err := time.Parse("2006-01-02", d)
		if err != nil {
			return nil, fmt.Errorf("invalid date %q, expected YYYY-MM-DD", d)
		}
		if _, err := tx.Exec(ctx, `
			INSERT INTO play_dates (play_date) VALUES ($1::date)
			ON CONFLICT (play_date) DO NOTHING
		`, parsed.Format("2006-01-02")); err != nil {
			return nil, fmt.Errorf("failed inserting play date: %w", err)
		}
	}
	if err := tx.Commit(ctx); err != nil {
		return nil, fmt.Errorf("failed committing play dates: %w", err)
	}
	return r.ListUpcoming(ctx)
}
