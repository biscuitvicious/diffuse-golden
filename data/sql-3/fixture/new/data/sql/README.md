# Observatory Telemetry Ledger (SQL)

Progressive PostgreSQL and ANSI SQL benchmark exercising schemas, CTEs, recursive queries, window frames, `LATERAL` JSONB joins, partitioning, PL/pgSQL triggers, and `EXPLAIN ANALYZE` diagnostics.

## Files

- `schema.sql` — Tables, hierarchy self-FK, generated columns, GIN index, and materialized view.
- `queries.sql` — Recursive CTE hierarchy, window frames, `LATERAL` JSONB expansion, `EXPLAIN ANALYZE`, and staged CTE upsert.
- `migrations/002_partitioned_rollup.sql` — Range-partitioned rollup table and PL/pgSQL validation trigger.
- `Makefile` — Verification (`make verify`).

## Current stage

Stage 3 — range partitioning, PL/pgSQL `$$...$$` trigger function, transactional savepoint, `EXPLAIN (ANALYZE, BUFFERS)`, and staged CTE upsert.
