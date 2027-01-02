/*
 * Observatory Telemetry Ledger — Stage 1 baseline schema.
 * Stores station metadata and timestamped optical/radio observations.
 */
CREATE SCHEMA IF NOT EXISTS telemetry;

CREATE TABLE telemetry.stations (
    id UUID PRIMARY KEY,
    "station_code" VARCHAR(64) NOT NULL UNIQUE,
    display_name TEXT NOT NULL,
    region VARCHAR(32) NOT NULL,
    latitude NUMERIC(9, 4) NOT NULL CHECK (latitude BETWEEN -90 AND 90),
    longitude NUMERIC(9, 4) NOT NULL CHECK (longitude BETWEEN -180 AND 180),
    elevation_m INTEGER NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Raw readings linked to stations with JSONB payload for spectral metadata.
CREATE TABLE telemetry.observations (
    id BIGSERIAL PRIMARY KEY,
    station_id UUID NOT NULL,
    observed_at TIMESTAMPTZ NOT NULL,
    seeing_arcsec NUMERIC(6, 3) CHECK (seeing_arcsec > 0),
    cloud_cover_pct NUMERIC(5, 2) CHECK (cloud_cover_pct BETWEEN 0 AND 100),
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    notes TEXT,
    CONSTRAINT fk_obs_station FOREIGN KEY (station_id)
        REFERENCES telemetry.stations (id) ON DELETE CASCADE
);

CREATE INDEX idx_obs_station_time
    ON telemetry.observations (station_id, observed_at DESC)
    WHERE seeing_arcsec IS NOT NULL;
