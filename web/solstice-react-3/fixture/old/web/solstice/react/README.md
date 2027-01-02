# Solstice React (TSX & JSX)

React implementation of the Solstice solar elevation clock exercising TypeScript generics, JSX/TSX markup, template literal interpolation, and a plain JSX status badge component across three progressive stages.

## Files

- `package.json`, `tsconfig.json` — React 19 and strict TypeScript JSX configuration.
- `src/types.ts` — Observatory station catalog, twilight phase helper, and telemetry formatting.
- `src/components/SolarDial.tsx` — SVG solar elevation dial and compound `SolarDial.Legend`.
- `src/components/DataTable.tsx` — Generic `DataTable<T extends { id: string }>` component.
- `src/components/StatusBadge.jsx` — Plain JSX status badge and `StatusBadge.Group`.
- `src/App.tsx` — Root application shell with station filter and fragment layout.
- `Makefile` — Verification (`make verify`).

## Current stage

Stage 2 — interactive station filter, generic `DataTable`, fragments, and compound components.
