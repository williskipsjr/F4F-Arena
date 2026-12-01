package handler

import (
	"encoding/json"
	"net/http"

	"github.com/williskipsjr/f4f-arena/backend/internal/repository/postgres"
)

type PlayDateHandler struct {
	repo *postgres.PlayDateRepository
}

func NewPlayDateHandler(repo *postgres.PlayDateRepository) *PlayDateHandler {
	return &PlayDateHandler{repo: repo}
}

func (h *PlayDateHandler) List(w http.ResponseWriter, r *http.Request) {
	dates, err := h.repo.ListUpcoming(r.Context())
	if err != nil {
		writeError(w, http.StatusInternalServerError, "INTERNAL_ERROR", err.Error())
		return
	}
	writeJSON(w, http.StatusOK, map[string]interface{}{"data": dates})
}

func (h *PlayDateHandler) Toggle(w http.ResponseWriter, r *http.Request) {
	var body struct {
		Date string  `json:"date"`
		Note *string `json:"note,omitempty"`
	}
	if err := json.NewDecoder(r.Body).Decode(&body); err != nil || body.Date == "" {
		writeError(w, http.StatusBadRequest, "BAD_REQUEST", "Valid date (YYYY-MM-DD) is required")
		return
	}
	marked, dates, err := h.repo.Toggle(r.Context(), body.Date, body.Note)
	if err != nil {
		writeError(w, http.StatusBadRequest, "BAD_REQUEST", err.Error())
		return
	}
	writeJSON(w, http.StatusOK, map[string]interface{}{
		"marked": marked,
		"data":   dates,
	})
}

func (h *PlayDateHandler) SetDates(w http.ResponseWriter, r *http.Request) {
	var body struct {
		Dates []string `json:"dates"`
	}
	if err := json.NewDecoder(r.Body).Decode(&body); err != nil {
		writeError(w, http.StatusBadRequest, "BAD_REQUEST", "Valid dates array is required")
		return
	}
	dates, err := h.repo.SetDates(r.Context(), body.Dates)
	if err != nil {
		writeError(w, http.StatusBadRequest, "BAD_REQUEST", err.Error())
		return
	}
	writeJSON(w, http.StatusOK, map[string]interface{}{
		"data": dates,
	})
}
