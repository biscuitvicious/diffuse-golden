# Observatory Federation Graph (`data/graphql`)

Progressive GraphQL benchmark exercising SDL schemas, multi-line block-string descriptions, interfaces, unions, repeatable directives, `@oneOf` inputs, `@defer`/`@stream`, Apollo Federation v2 directives, and introspection/batch operations.

## Files

- `schema.graphql` — Core GraphQL SDL schema, scalars, interfaces, enums, and root types.
- `operations.gql` — Queries, fragments, variables, and mutations.
- `Makefile` — Verification (`make verify`).

## Current stage

Stage 1 — core observatory SDL schema, multi-interface types, custom scalars, enums, context-sensitive field names, and baseline query/mutation operations.
