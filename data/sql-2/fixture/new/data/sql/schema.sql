/*
 * Observatory Telemetry Ledger — Stage 2 schema.
 * Adds station hierarchy, generated sky-quality column, GIN index, and rollup view.
 */
CREATE SCHEMA IF NOT EXISTS telemetry;

CREATE TABLE telemetry.stations (
    id UUID PRIMARY KEY,
    parent_station_id UUID REFERENCES telemetry.stations (id) ON DELETE SET NULL,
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

ALTER TABLE telemetry.observations
    ADD COLUMN clear_fraction NUMERIC(5, 4)
        GENERATED ALWAYS AS (
            COALESCE((100.0 - cloud_cover_pct) / 100.0, 0.0)
        ) STORED;

CREATE INDEX idx_obs_station_time
    ON telemetry.observations (station_id, observed_at DESC)
    WHERE seeing_arcsec IS NOT NULL;

CREATE INDEX idx_obs_payload_gin
    ON telemetry.observations USING gin (payload);

CREATE MATERIALIZED VIEW telemetry.daily_station_rollup AS
SELECT
    station_id,
    date_trunc('day', observed_at) AS obs_day,
    COUNT(*) AS total_samples,
    COUNT(*) FILTER (WHERE cloud_cover_pct <= 20) AS clear_samples,
    ROUND(AVG(seeing_arcsec), 3) AS mean_seeing
FROM telemetry.observations
GROUP BY station_id, date_trunc('day', observed_at);
