/*
 * Migration 002: range-partitioned observation rollup and PL/pgSQL guard trigger.
 */
BEGIN;

SAVEPOINT before_partitioned_rollup;

CREATE TABLE telemetry.observations_archive (
    id BIGINT NOT NULL,
    station_id UUID NOT NULL,
    observed_at TIMESTAMPTZ NOT NULL,
    seeing_arcsec NUMERIC(6, 3),
    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
    PRIMARY KEY (id, observed_at)
) PARTITION BY RANGE (observed_at);

CREATE TABLE telemetry.observations_archive_2027_q1
    PARTITION OF telemetry.observations_archive
    FOR VALUES FROM ('2027-01-01T00:00:00Z') TO ('2027-04-01T00:00:00Z');

CREATE OR REPLACE FUNCTION telemetry.validate_observation()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    max_allowed CONSTANT NUMERIC := 20.0;
BEGIN
    IF NEW.seeing_arcsec IS NOT NULL AND NEW.seeing_arcsec > max_allowed THEN
        RAISE EXCEPTION 'Unrealistic seeing value: % for station %',
            NEW.seeing_arcsec, NEW.station_id;
    END IF;
    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_validate_observation ON telemetry.observations;
CREATE TRIGGER trg_validate_observation
    BEFORE INSERT OR UPDATE OF seeing_arcsec
    ON telemetry.observations
    FOR EACH ROW
    EXECUTE FUNCTION telemetry.validate_observation();

COMMIT;
