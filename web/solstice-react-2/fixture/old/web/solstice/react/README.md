# Solstice React (TSX & JSX)

React implementation of the Solstice solar elevation clock exercising TypeScript generics, JSX/TSX markup, template literal interpolation, and a plain JSX status badge component across three progressive stages.

## Files

- `package.json`, `tsconfig.json` — React 19 and strict TypeScript JSX configuration.
- `src/types.ts` — Observatory station catalog and solar elevation helpers.
- `src/components/SolarDial.tsx` — SVG solar elevation dial component.
- `src/components/StatusBadge.jsx` — Plain JSX status badge with spread props and inline styles.
- `src/App.tsx` — Root application shell.
- `Makefile` — Verification (`make verify`).

## Current stage

Stage 1 — baseline solar clock dial with `SolarDial.tsx`, `StatusBadge.jsx`, and `App.tsx`.
