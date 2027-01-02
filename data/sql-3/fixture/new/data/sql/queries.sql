-- /* not a block comment: recursive hierarchy + window frames + LATERAL JSONB */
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
ORDER BY depth ASC, rolling_seeing_7 ASC NULLS LAST
FETCH FIRST 50 ROWS ONLY;

-- Diagnostic query for stale calibrations using EXPLAIN (ANALYZE, BUFFERS).
EXPLAIN (ANALYZE, BUFFERS)
SELECT DISTINCT ON (o.station_id)
    o.station_id,
    o.observed_at,
    o.seeing_arcsec
FROM telemetry.observations AS o
WHERE o.seeing_arcsec > 1e-4
  AND (o.elevation_flags & 0x1F) <> 0
  AND COALESCE(o.notes, '') SIMILAR TO '%(cal|drift)%'
EXCEPT
SELECT
    a.station_id,
    a.observed_at,
    a.seeing_arcsec
FROM telemetry.observations_archive AS a
ORDER BY station_id, observed_at DESC NULLS LAST
FETCH FIRST 25 ROWS ONLY;

/*
 * Staged CTE upsert pipeline handling single-quoted apostrophes ('O''Brien Dome').
 * Multiple incoming rows are deduplicated before hitting the target table.
 */
WITH staged AS (
    SELECT
        $1::uuid AS id,
        'obrien-north'::varchar(64) AS "station_code",
        'O''Brien Dome'::text AS display_name,
        :region::varchar(32) AS region,
        -32.3801::numeric(9, 4) AS latitude,
        20.8106::numeric(9, 4) AS longitude,
        1798::integer AS elevation_m,
        TRUE AS active
)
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
SELECT
    id,
    "station_code",
    display_name,
    region,
    latitude,
    longitude,
    elevation_m,
    active
FROM staged
ON CONFLICT ("station_code") DO UPDATE SET
    display_name = EXCLUDED.display_name,
    elevation_m = EXCLUDED.elevation_m,
    active = TRUE
RETURNING id, "station_code", display_name;
