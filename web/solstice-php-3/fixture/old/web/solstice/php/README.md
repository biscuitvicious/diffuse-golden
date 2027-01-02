# Solstice PHP (`web/solstice/php`)

Progressive PHP 8.3/8.4 benchmark exercising pure PHP classes/enums/attributes/traits/generators alongside hybrid HTML+PHP `.phtml` templates with inline `<?php ... ?>` / `<?= ... ?>`, `<style>`, and `<script>`.

## Files

- `src/Station.php` — Backed `Region` enum, `Route` attribute, and `readonly class Station` value model.
- `src/SolarCalculator.php` — Arrow functions, union types, spaceship `<=>`, `??=`, and heredoc/nowdoc helpers.
- `templates/dashboard.phtml` — Hybrid HTML5/CSS/PHP observatory dashboard with region filter form.
- `Makefile` — Verification (`make verify`).

## Current stage

Stage 2 — PHP 8 attributes (`#[Attribute]`, `#[Route(...)]`, `#[Override]`), `#` line comments, arrow functions, union types, named arguments, `<=>`, `??=`, heredoc/nowdoc, and inline `<?= ... ?>` inside `<option>` attributes.
