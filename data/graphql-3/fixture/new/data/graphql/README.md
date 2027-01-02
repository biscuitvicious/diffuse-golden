# Observatory Federation Graph (`data/graphql`)

Progressive GraphQL benchmark exercising SDL schemas, multi-line block-string descriptions, interfaces, unions, repeatable directives, `@oneOf` inputs, `@defer`/`@stream`, Apollo Federation v2 directives, and introspection/batch operations.

## Files

- `schema.graphql` — Core GraphQL SDL schema, scalars, interfaces, unions, directives, and root types.
- `federation.graphql` — Apollo Federation v2 subgraph directives, entity keys, and `@interfaceObject` extensions.
- `operations.gql` — Composed fragments, `@defer`/`@stream`, introspection, subscriptions, and batch mutations.
- `Makefile` — Verification (`make verify`).

## Current stage

Stage 3 — Apollo Federation v2 subgraph (`@link`, composite `@key`, `@shareable`, `@tag`, `@override`, `@inaccessible`, `@requires`, `@provides`, `@interfaceObject`, `@composeDirective`), composed fragments, schema introspection, and multi-alias batch mutations.
