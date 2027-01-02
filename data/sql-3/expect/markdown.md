### Diff Summary

**4 files changed**: **-17** deletions, **+92** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `data/sql/Makefile` | `135B` | -1 | +1 |
| `data/sql/README.md` | `0.8kB +157B` | -2 | +3 |
| `data/sql/queries.sql` | `3.6kB +1kB` | -14 | +45 |
| `data/sql/migrations/002_partitioned_rollup.sql` | `added, +1.2kB` | -0 | +43 |

<details open>
<summary><b>data/sql/Makefile</b> <code>(135B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 2
+STAGE = 3
 PYTHON ?= python3
 
 .PHONY: verify clean
 
```

</details>

<details open>
<summary><b>data/sql/README.md</b> <code>(0.8kB +157B: -2 +3)</code></summary>

```diff
@@ -4,10 +4,11 @@
 
 ## Files
 
 - `schema.sql` — Tables, hierarchy self-FK, generated columns, GIN index, and materialized view.
-- `queries.sql` — Recursive CTE hierarchy, window frames, `LATERAL` JSONB expansion, and upsert.
+- `queries.sql` — Recursive CTE hierarchy, window frames, `LATERAL` JSONB expansion, `EXPLAIN ANALYZE`, and staged CTE upsert.
+- `migrations/002_partitioned_rollup.sql` — Range-partitioned rollup table and PL/pgSQL validation trigger.
 - `Makefile` — Verification (`make verify`).
 
 ## Current stage
 
-Stage 2 — recursive station tree CTE, sliding window frames, `FILTER` aggregates, and `LATERAL` JSONB spectral band extraction.
+Stage 3 — range partitioning, PL/pgSQL `$$...$$` trigger function, transactional savepoint, `EXPLAIN (ANALYZE, BUFFERS)`, and staged CTE upsert.
```

</details>

<details open>
<summary><b>data/sql/queries.sql</b> <code>(3.6kB +1kB: -14 +45)</code></summary>

```diff
@@ -1,5 +1,5 @@
--- Recursive hierarchy traversal with cycle protection + window frames + LATERAL JSONB.
+-- /* not a block comment: recursive hierarchy + window frames + LATERAL JSONB */
 WITH RECURSIVE station_tree AS (
     SELECT
         s.id,
         s.parent_station_id,

@@ -65,14 +65,45 @@
     high_snr_count,
     clean_note
 FROM windowed
 WHERE recency_rank <= 5
-ORDER BY depth ASC, rolling_seeing_7 ASC
-LIMIT 50;
+ORDER BY depth ASC, rolling_seeing_7 ASC NULLS LAST
+FETCH FIRST 50 ROWS ONLY;
+
+-- Diagnostic query for stale calibrations using EXPLAIN (ANALYZE, BUFFERS).
+EXPLAIN (ANALYZE, BUFFERS)
+SELECT DISTINCT ON (o.station_id)
+    o.station_id,
+    o.observed_at,
+    o.seeing_arcsec
+FROM telemetry.observations AS o
+WHERE o.seeing_arcsec > 1e-4
+  AND (o.elevation_flags & 0x1F) <> 0
+  AND COALESCE(o.notes, '') SIMILAR TO '%(cal|drift)%'
+EXCEPT
+SELECT
+    a.station_id,
+    a.observed_at,
+    a.seeing_arcsec
+FROM telemetry.observations_archive AS a
+ORDER BY station_id, observed_at DESC NULLS LAST
+FETCH FIRST 25 ROWS ONLY;
 
 /*
- * Parameterized upsert handling single-quoted apostrophes ('O''Brien Dome').
+ * Staged CTE upsert pipeline handling single-quoted apostrophes ('O''Brien Dome').
+ * Multiple incoming rows are deduplicated before hitting the target table.
  */
+WITH staged AS (
+    SELECT
+        $1::uuid AS id,
+        'obrien-north'::varchar(64) AS "station_code",
+        'O''Brien Dome'::text AS display_name,
+        :region::varchar(32) AS region,
+        -32.3801::numeric(9, 4) AS latitude,
+        20.8106::numeric(9, 4) AS longitude,
+        1798::integer AS elevation_m,
+        TRUE AS active
+)
 INSERT INTO telemetry.stations (
     id,
     "station_code",
     display_name,

@@ -81,18 +112,18 @@
     longitude,
     elevation_m,
     active
 )
-VALUES (
-    $1,
-    'obrien-north',
-    'O''Brien Dome',
-    :region,
-    -32.3801,
-    20.8106,
-    1798,
-    TRUE
-)
+SELECT
+    id,
+    "station_code",
+    display_name,
+    region,
+    latitude,
+    longitude,
+    elevation_m,
+    active
+FROM staged
 ON CONFLICT ("station_code") DO UPDATE SET
     display_name = EXCLUDED.display_name,
     elevation_m = EXCLUDED.elevation_m,
     active = TRUE
```

</details>

<details open>
<summary><b>data/sql/migrations/002_partitioned_rollup.sql</b> <code>(added, +1.2kB: -0 +43)</code></summary>

```diff
@@ -1,0 +1,43 @@
+/*
+ * Migration 002: range-partitioned observation rollup and PL/pgSQL guard trigger.
+ */
+BEGIN;
+
+SAVEPOINT before_partitioned_rollup;
+
+CREATE TABLE telemetry.observations_archive (
+    id BIGINT NOT NULL,
+    station_id UUID NOT NULL,
+    observed_at TIMESTAMPTZ NOT NULL,
+    seeing_arcsec NUMERIC(6, 3),
+    payload JSONB NOT NULL DEFAULT '{}'::jsonb,
+    PRIMARY KEY (id, observed_at)
+) PARTITION BY RANGE (observed_at);
+
+CREATE TABLE telemetry.observations_archive_2027_q1
+    PARTITION OF telemetry.observations_archive
+    FOR VALUES FROM ('2027-01-01T00:00:00Z') TO ('2027-04-01T00:00:00Z');
+
+CREATE OR REPLACE FUNCTION telemetry.validate_observation()
+RETURNS TRIGGER
+LANGUAGE plpgsql
+AS $$
+DECLARE
+    max_allowed CONSTANT NUMERIC := 20.0;
+BEGIN
+    IF NEW.seeing_arcsec IS NOT NULL AND NEW.seeing_arcsec > max_allowed THEN
+        RAISE EXCEPTION 'Unrealistic seeing value: % for station %',
+            NEW.seeing_arcsec, NEW.station_id;
+    END IF;
+    RETURN NEW;
+END;
+$$;
+
+DROP TRIGGER IF EXISTS trg_validate_observation ON telemetry.observations;
+CREATE TRIGGER trg_validate_observation
+    BEFORE INSERT OR UPDATE OF seeing_arcsec
+    ON telemetry.observations
+    FOR EACH ROW
+    EXECUTE FUNCTION telemetry.validate_observation();
+
+COMMIT;
```

</details>
