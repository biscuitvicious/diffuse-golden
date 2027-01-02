-- Baseline rolling summary across active stations in a region.
WITH recent_obs AS (
    SELECT
        o.station_id,
        o.observed_at,
        o.seeing_arcsec,
        o.cloud_cover_pct
    FROM telemetry.observations AS o
    WHERE o.observed_at >= $1
      AND o.seeing_arcsec IS NOT NULL
),
station_stats AS (
    SELECT
        s.id,
        s."station_code",
        s.display_name,
        COUNT(r.observed_at) AS sample_count,
        AVG(r.seeing_arcsec) AS avg_seeing,
        COALESCE(MIN(r.cloud_cover_pct), 0) AS best_cloud_pct
    FROM telemetry.stations AS s
    LEFT JOIN recent_obs AS r ON r.station_id = s.id
    WHERE s.active = TRUE
      AND s.region = :region
    GROUP BY s.id, s."station_code", s.display_name
)
SELECT
    "station_code",
    display_name,
    sample_count,
    ROUND(avg_seeing, 3) AS avg_seeing,
    best_cloud_pct
FROM station_stats
HAVING COUNT(*) > 0
ORDER BY avg_seeing ASC
LIMIT 25;

/*
 * Parameterized upsert handling single-quoted apostrophes ('O''Brien Dome').
 */
INSERT INTO telemetry.stations (
    id,
    "station_code",
    display_name,
    region,
    latitude,
    longitude,
    elevation_m,
    active
)
VALUES (
    $1,
    'obrien-north',
    'O''Brien Dome',
    :region,
    -32.3801,
    20.8106,
    1798,
    TRUE
)
ON CONFLICT ("station_code") DO UPDATE SET
    display_name = EXCLUDED.display_name,
    elevation_m = EXCLUDED.elevation_m,
    active = TRUE
RETURNING id, "station_code", display_name;
