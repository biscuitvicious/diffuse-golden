# Observatory Telemetry Ledger (SQL)

Progressive PostgreSQL and ANSI SQL benchmark exercising schemas, CTEs, recursive queries, window frames, `LATERAL` JSONB joins, partitioning, PL/pgSQL triggers, and `EXPLAIN ANALYZE` diagnostics.

## Files

- `schema.sql` — Tables, constraints, indexes, and rollup views.
- `queries.sql` — Analytical queries and station upsert pipeline.
- `Makefile` — Verification (`make verify`).

## Current stage

Stage 1 — baseline `stations` / `observations` schema, partial index, multi-CTE rolling summary, and parameterized upsert.
