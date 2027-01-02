# Solstice PHP (`web/solstice/php`)

Progressive PHP 8.3/8.4 benchmark exercising pure PHP classes/enums/attributes/traits/generators alongside hybrid HTML+PHP `.phtml` templates with inline `<?php ... ?>` / `<?= ... ?>`, `<style>`, and `<script>`.

## Files

- `src/Station.php` — Backed `Region` enum and `readonly class Station` value model.
- `templates/dashboard.phtml` — Hybrid HTML5/CSS/PHP observatory dashboard view.
- `Makefile` — Verification (`make verify`).

## Current stage

Stage 1 — PHP 8.3 `Station` model (`declare`, `namespace`, `enum`, `readonly class`, `match`, `?->`, `??`, PHPDoc) and hybrid HTML/PHP dashboard template.
