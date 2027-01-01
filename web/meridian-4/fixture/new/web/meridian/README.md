# Meridian Observatory

Static HTML5, CSS3, and XML skywatching almanac following `../SPEC.md`.

## Files

- `index.html` — Primary observation log with hero plate, three featured entries, and accessibility landmarks.
- `archive.html` — Ephemeris observation table and collapsible instrument logs.
- `styles.css` — Dark/light theme tokens, `@supports (color: oklch(...))`, `@keyframes`, and responsive layout.
- `assets/emblem.svg` — `currentColor`-adaptive meridian observatory vector emblem.
- `assets/{hero-dome.jpg,lunar-transit.png,comet-plate.jpg}` — Editorial astronomy illustrations.
- `feed.xml` — Atom 1.0 syndication feed with `<![CDATA[...]]>` summaries.
- `sitemap.xml` — XML sitemap for site pages.
- `Makefile` — Verification (`make verify`) and local preview (`make serve`).

## Current stage

Stage 4 — dark/light theming, motion with reduced-motion respect, accessibility polish, and Log 043.
