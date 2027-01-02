# Solstice React (TSX & JSX)

React implementation of the Solstice solar elevation clock exercising TypeScript generics, JSX/TSX markup, template literal interpolation, and a plain JSX status badge component across three progressive stages.

## Files

- `package.json`, `tsconfig.json` — React 19 and strict TypeScript JSX configuration.
- `src/types.ts` — Observatory station catalog, theme palettes, twilight helper, and CSV export.
- `src/components/SolarDial.tsx` — Theme-aware SVG solar dial with zenith ticks and `SolarDial.Legend`.
- `src/components/DataTable.tsx` — Sortable generic `DataTable<T extends { id: string }>` with empty state.
- `src/components/StatusBadge.jsx` — Plain JSX status badge with compact mode, `aria-live`, and `StatusBadge.Group`.
- `src/App.tsx` — Root shell with theme switcher, keyboard shortcuts, export controls, and print footer.
- `Makefile` — Verification (`make verify`).

## Current stage

Stage 3 — theme switcher, keyboard shortcuts, sortable table, telemetry export, and print view.
