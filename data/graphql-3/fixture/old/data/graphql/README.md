# Observatory Federation Graph (`data/graphql`)

Progressive GraphQL benchmark exercising SDL schemas, multi-line block-string descriptions, interfaces, unions, repeatable directives, `@oneOf` inputs, `@defer`/`@stream`, Apollo Federation v2 directives, and introspection/batch operations.

## Files

- `schema.graphql` — Core GraphQL SDL schema, scalars, interfaces, enums, and root types.
- `operations.gql` — Queries, fragments, variables, and mutations.
- `Makefile` — Verification (`make verify`).

## Current stage

Stage 2 — union telemetry streams, `Calibrated` interface, repeatable `@rateLimit`/`@auth` directives, `@oneOf` lookup input, `@defer`/`@stream`, inline fragments, and `Subscription` root type.
