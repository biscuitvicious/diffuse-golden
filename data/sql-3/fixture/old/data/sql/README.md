# Observatory Telemetry Ledger (SQL)

Progressive PostgreSQL and ANSI SQL benchmark exercising schemas, CTEs, recursive queries, window frames, `LATERAL` JSONB joins, partitioning, PL/pgSQL triggers, and `EXPLAIN ANALYZE` diagnostics.

## Files

- `schema.sql` — Tables, hierarchy self-FK, generated columns, GIN index, and materialized view.
- `queries.sql` — Recursive CTE hierarchy, window frames, `LATERAL` JSONB expansion, and upsert.
- `Makefile` — Verification (`make verify`).

## Current stage

Stage 2 — recursive station tree CTE, sliding window frames, `FILTER` aggregates, and `LATERAL` JSONB spectral band extraction.
