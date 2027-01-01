# Solstice

Single-page HTML5 solar clock and daylight calculator exercising inline CSS, embedded JavaScript, embedded JSON, DOM event handlers, and SVG assets with embedded `<style>` blocks.

## Files

- `index.html` — Single-page application with inline `<style>`, `style="..."`, inline `<svg>`, DOM event handlers, JSDoc-annotated `<script>`, single-line `<script>`, JSON-LD, importmap, ES module, and plain text note.
- `assets/dial.svg` — Theme-adaptive solar elevation dial SVG with `currentColor` and embedded `<style>`.
- `assets/compass.svg` — Theme-adaptive azimuth compass rose SVG with `currentColor` and embedded `<style>`.
- `assets/twilight-band.svg` — Twilight phase band SVG with embedded `<style>` and inline gradient stop styles.
- `Makefile` — Verification (`make verify`) and local preview (`make serve`).

## Current stage

Stage 3 — theme switcher (`light`/`dark`/`dusk`), OKLCH probe, JSON-LD, importmap, ES module, plain-text script, and twilight band SVG.
