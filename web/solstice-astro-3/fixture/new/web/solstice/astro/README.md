# Solar Dial Islands

Combined multi-framework solar clock dial exercising Astro, Vue 3, Svelte 5, Markdown frontmatter (YAML and TOML), and YAML data files.

## Files

- `astro.config.mjs`, `package.json` — Astro integration configuration for Vue and Svelte.
- `src/layouts/Layout.astro`, `src/pages/index.astro` — Astro page shell and island composition.
- `src/components/SolarDial.vue` — Vue 3 solar elevation dial component.
- `src/components/StationPanel.svelte` — Svelte station selector panel.
- `src/data/stations.yaml` — Observatory station catalog.
- `src/content/almanac.md` — Markdown almanac note with YAML frontmatter.
- `src/content/notes.md` — Engineering notes with TOML frontmatter and Svelte/Astro code fences.
- `Makefile` — Verification (`make verify`).

## Current stage

Stage 3 — TOML frontmatter notes, async Svelte blocks (`{#await}`, `{#key}`), Vue keyboard shortcuts/`v-model`/`v-show`, JSON-LD, and print stylesheet.
