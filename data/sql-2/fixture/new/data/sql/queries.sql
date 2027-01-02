-- Recursive hierarchy traversal with cycle protection + window frames + LATERAL JSONB.
WITH RECURSIVE station_tree AS (
    SELECT
        s.id,
        s.parent_station_id,
        s."station_code",
        s.display_name,
        0 AS depth,
        ARRAY[s.id] AS path
    FROM telemetry.stations AS s
    WHERE s.parent_station_id IS NULL
      AND s.active = TRUE
      AND s.region = :region
    UNION ALL
    SELECT
        c.id,
        c.parent_station_id,
        c."station_code",
        c.display_name,
        t.depth + 1 AS depth,
        t.path || c.id AS path
    FROM telemetry.stations AS c
    INNER JOIN station_tree AS t ON t.id = c.parent_station_id
    WHERE c.active = TRUE
      AND NOT (c.id = ANY(t.path))
),
scored_bands AS (
    select
        st."station_code",
        st.depth,
        o.observed_at,
        o.seeing_arcsec,
        o.cloud_cover_pct,
        (band.entry->>'snr')::numeric AS band_snr,
        COALESCE(NULLIF(trim(o.notes), ''), 'nominal') AS clean_note
    from telemetry.observations AS o
    inner join station_tree AS st ON st.id = o.station_id
    LEFT JOIN LATERAL jsonb_array_elements(o.payload->'bands') AS band(entry) ON TRUE
    where o.observed_at >= $1
      AND o.payload @> '{"calibrated": true}'::jsonb
      AND COALESCE(o.notes, '') !~* 'cloud|haze'
),
windowed AS (
    SELECT
        "station_code",
        depth,
        observed_at,
        AVG(seeing_arcsec) OVER (
            PARTITION BY "station_code"
            ORDER BY observed_at
            ROWS BETWEEN 6 PRECEDING AND CURRENT ROW
        ) AS rolling_seeing_7,
        LAG(seeing_arcsec) OVER w AS prev_seeing,
        DENSE_RANK() OVER w AS recency_rank,
        COUNT(*) FILTER (WHERE band_snr >= 12.5) OVER w AS high_snr_count,
        clean_note
    FROM scored_bands
    WINDOW w AS (PARTITION BY "station_code" ORDER BY observed_at DESC)
)
SELECT
    "station_code",
    depth,
    ROUND(rolling_seeing_7, 3) AS rolling_seeing_7,
    ROUND(rolling_seeing_7 - prev_seeing, 3) AS seeing_delta,
    high_snr_count,
    clean_note
FROM windowed
WHERE recency_rank <= 5
ORDER BY depth ASC, rolling_seeing_7 ASC
LIMIT 50;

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
