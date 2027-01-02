# Solstice Stylesheets (SCSS & Less)

Standalone stylesheet benchmark pairing modular SCSS with a companion Less theme file across three progressive stages.

## Files

- `index.html` — Minimal Solstice Solar Clock DOM skeleton.
- `_tokens.scss` — Shared SCSS palette and spacing variables (`!default`).
- `_mixins.scss` — SCSS functions (`rem`) and mixins (`clearfix`, `card`, `focus-ring`).
- `main.scss` — Entry SCSS stylesheet using `@forward`, `@use`, and `@include`.
- `legacy-theme.less` — Companion Less stylesheet (`@var` variables, `//` comments, `&` nesting).
- `Makefile` — Verification (`make verify`).

## Current stage

Stage 2 — modular `@use`/`@forward` split, SCSS mixins/functions/`@if`, and Less `@{...}` interpolation.
