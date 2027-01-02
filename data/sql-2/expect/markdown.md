### Diff Summary

**4 files changed**: **-32** deletions, **+87** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `data/sql/Makefile` | `135B` | -1 | +1 |
| `data/sql/README.md` | `0.6kB +68B` | -3 | +3 |
| `data/sql/queries.sql` | `2.6kB +1.2kB` | -26 | +61 |
| `data/sql/schema.sql` | `2kB +0.7kB` | -2 | +22 |

<details open>
<summary><b>data/sql/Makefile</b> <code>(135B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 1
+STAGE = 2
 PYTHON ?= python3
 
 .PHONY: verify clean
 
```

</details>

<details open>
<summary><b>data/sql/README.md</b> <code>(0.6kB +68B: -3 +3)</code></summary>

```diff
@@ -3,11 +3,11 @@
 Progressive PostgreSQL and ANSI SQL benchmark exercising schemas, CTEs, recursive queries, window frames, `LATERAL` JSONB joins, partitioning, PL/pgSQL triggers, and `EXPLAIN ANALYZE` diagnostics.
 
 ## Files
 
-- `schema.sql` — Tables, constraints, indexes, and rollup views.
-- `queries.sql` — Analytical queries and station upsert pipeline.
+- `schema.sql` — Tables, hierarchy self-FK, generated columns, GIN index, and materialized view.
+- `queries.sql` — Recursive CTE hierarchy, window frames, `LATERAL` JSONB expansion, and upsert.
 - `Makefile` — Verification (`make verify`).
 
 ## Current stage
 
-Stage 1 — baseline `stations` / `observations` schema, partial index, multi-CTE rolling summary, and parameterized upsert.
+Stage 2 — recursive station tree CTE, sliding window frames, `FILTER` aggregates, and `LATERAL` JSONB spectral band extraction.
```

</details>

<details open>
<summary><b>data/sql/queries.sql</b> <code>(2.6kB +1.2kB: -26 +61)</code></summary>

```diff
@@ -1,39 +1,74 @@
--- Baseline rolling summary across active stations in a region.
-WITH recent_obs AS (
-    SELECT
-        o.station_id,
-        o.observed_at,
-        o.seeing_arcsec,
-        o.cloud_cover_pct
-    FROM telemetry.observations AS o
-    WHERE o.observed_at >= $1
-      AND o.seeing_arcsec IS NOT NULL
-),
-station_stats AS (
+-- Recursive hierarchy traversal with cycle protection + window frames + LATERAL JSONB.
+WITH RECURSIVE station_tree AS (
     SELECT
         s.id,
+        s.parent_station_id,
         s."station_code",
         s.display_name,
-        COUNT(r.observed_at) AS sample_count,
-        AVG(r.seeing_arcsec) AS avg_seeing,
-        COALESCE(MIN(r.cloud_cover_pct), 0) AS best_cloud_pct
+        0 AS depth,
+        ARRAY[s.id] AS path
     FROM telemetry.stations AS s
-    LEFT JOIN recent_obs AS r ON r.station_id = s.id
-    WHERE s.active = TRUE
+    WHERE s.parent_station_id IS NULL
+      AND s.active = TRUE
       AND s.region = :region
-    GROUP BY s.id, s."station_code", s.display_name
+    UNION ALL
+    SELECT
+        c.id,
+        c.parent_station_id,
+        c."station_code",
+        c.display_name,
+        t.depth + 1 AS depth,
+        t.path || c.id AS path
+    FROM telemetry.stations AS c
+    INNER JOIN station_tree AS t ON t.id = c.parent_station_id
+    WHERE c.active = TRUE
+      AND NOT (c.id = ANY(t.path))
+),
+scored_bands AS (
+    select
+        st."station_code",
+        st.depth,
+        o.observed_at,
+        o.seeing_arcsec,
+        o.cloud_cover_pct,
+        (band.entry->>'snr')::numeric AS band_snr,
+        COALESCE(NULLIF(trim(o.notes), ''), 'nominal') AS clean_note
+    from telemetry.observations AS o
+    inner join station_tree AS st ON st.id = o.station_id
+    LEFT JOIN LATERAL jsonb_array_elements(o.payload->'bands') AS band(entry) ON TRUE
+    where o.observed_at >= $1
+      AND o.payload @> '{"calibrated": true}'::jsonb
+      AND COALESCE(o.notes, '') !~* 'cloud|haze'
+),
+windowed AS (
+    SELECT
+        "station_code",
+        depth,
+        observed_at,
+        AVG(seeing_arcsec) OVER (
+            PARTITION BY "station_code"
+            ORDER BY observed_at
+            ROWS BETWEEN 6 PRECEDING AND CURRENT ROW
+        ) AS rolling_seeing_7,
+        LAG(seeing_arcsec) OVER w AS prev_seeing,
+        DENSE_RANK() OVER w AS recency_rank,
+        COUNT(*) FILTER (WHERE band_snr >= 12.5) OVER w AS high_snr_count,
+        clean_note
+    FROM scored_bands
+    WINDOW w AS (PARTITION BY "station_code" ORDER BY observed_at DESC)
 )
 SELECT
     "station_code",
-    display_name,
-    sample_count,
-    ROUND(avg_seeing, 3) AS avg_seeing,
-    best_cloud_pct
-FROM station_stats
-HAVING COUNT(*) > 0
-ORDER BY avg_seeing ASC
-LIMIT 25;
+    depth,
+    ROUND(rolling_seeing_7, 3) AS rolling_seeing_7,
+    ROUND(rolling_seeing_7 - prev_seeing, 3) AS seeing_delta,
+    high_snr_count,
+    clean_note
+FROM windowed
+WHERE recency_rank <= 5
+ORDER BY depth ASC, rolling_seeing_7 ASC
+LIMIT 50;
 
 /*
  * Parameterized upsert handling single-quoted apostrophes ('O''Brien Dome').
  */
```

</details>

<details open>
<summary><b>data/sql/schema.sql</b> <code>(2kB +0.7kB: -2 +22)</code></summary>

```diff
@@ -1,12 +1,13 @@
 /*
- * Observatory Telemetry Ledger — Stage 1 baseline schema.
- * Stores station metadata and timestamped optical/radio observations.
+ * Observatory Telemetry Ledger — Stage 2 schema.
+ * Adds station hierarchy, generated sky-quality column, GIN index, and rollup view.
  */
 CREATE SCHEMA IF NOT EXISTS telemetry;
 
 CREATE TABLE telemetry.stations (
     id UUID PRIMARY KEY,
+    parent_station_id UUID REFERENCES telemetry.stations (id) ON DELETE SET NULL,
     "station_code" VARCHAR(64) NOT NULL UNIQUE,
     display_name TEXT NOT NULL,
     region VARCHAR(32) NOT NULL,
     latitude NUMERIC(9, 4) NOT NULL CHECK (latitude BETWEEN -90 AND 90),

@@ -28,7 +29,26 @@
     CONSTRAINT fk_obs_station FOREIGN KEY (station_id)
         REFERENCES telemetry.stations (id) ON DELETE CASCADE
 );
 
+ALTER TABLE telemetry.observations
+    ADD COLUMN clear_fraction NUMERIC(5, 4)
+        GENERATED ALWAYS AS (
+            COALESCE((100.0 - cloud_cover_pct) / 100.0, 0.0)
+        ) STORED;
+
 CREATE INDEX idx_obs_station_time
     ON telemetry.observations (station_id, observed_at DESC)
     WHERE seeing_arcsec IS NOT NULL;
+
+CREATE INDEX idx_obs_payload_gin
+    ON telemetry.observations USING gin (payload);
+
+CREATE MATERIALIZED VIEW telemetry.daily_station_rollup AS
+SELECT
+    station_id,
+    date_trunc('day', observed_at) AS obs_day,
+    COUNT(*) AS total_samples,
+    COUNT(*) FILTER (WHERE cloud_cover_pct <= 20) AS clear_samples,
+    ROUND(AVG(seeing_arcsec), 3) AS mean_seeing
+FROM telemetry.observations
+GROUP BY station_id, date_trunc('day', observed_at);
```

</details>
