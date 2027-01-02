# Solstice PHP (`web/solstice/php`)

Progressive PHP 8.3/8.4 benchmark exercising pure PHP classes/enums/attributes/traits/generators alongside hybrid HTML+PHP `.phtml` templates with inline `<?php ... ?>` / `<?= ... ?>`, `<style>`, and `<script>`.

## Files

- `src/Station.php` — Backed `Region` enum, `Route` attribute, and `readonly class Station` value model.
- `src/SolarCalculator.php` — Arrow functions, union types, spaceship `<=>`, `??=`, and heredoc/nowdoc helpers.
- `src/TelemetryExporter.php` — Interface, trait, generator (`yield`), exception handling, and numeric literals.
- `templates/dashboard.phtml` — Hybrid HTML5/CSS/JS/PHP observatory dashboard with region filter form.
- `Makefile` — Verification (`make verify`).

## Current stage

Stage 3 — `TelemetryFormat` interface, `LogsTelemetry` trait, `yield` generator, `try`/`catch`/`finally`, `self::`/`static::`, `__DIR__`/`__CLASS__`, numeric literals (`0x1F`, `0b1010`, `1_000`, `1.5e-3`), and hybrid `<style>` + `<script>` + PHP dashboard view.
