### Diff Summary

**5 files changed**: **-5** deletions, **+113** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `web/solstice/php/Makefile` | `135B` | -1 | +1 |
| `web/solstice/php/README.md` | `0.9kB +225B` | -3 | +4 |
| `web/solstice/php/src/Station.php` | `1.6kB +221B` | -0 | +8 |
| `web/solstice/php/templates/dashboard.phtml` | `2.5kB +0.7kB` | -1 | +18 |
| `web/solstice/php/src/SolarCalculator.php` | `added, +2kB` | -0 | +82 |

<details open>
<summary><b>web/solstice/php/Makefile</b> <code>(135B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 1
+STAGE = 2
 PYTHON ?= python3
 
 .PHONY: verify clean
 
```

</details>

<details open>
<summary><b>web/solstice/php/README.md</b> <code>(0.9kB +225B: -3 +4)</code></summary>

```diff
@@ -3,11 +3,12 @@
 Progressive PHP 8.3/8.4 benchmark exercising pure PHP classes/enums/attributes/traits/generators alongside hybrid HTML+PHP `.phtml` templates with inline `<?php ... ?>` / `<?= ... ?>`, `<style>`, and `<script>`.
 
 ## Files
 
-- `src/Station.php` — Backed `Region` enum and `readonly class Station` value model.
-- `templates/dashboard.phtml` — Hybrid HTML5/CSS/PHP observatory dashboard view.
+- `src/Station.php` — Backed `Region` enum, `Route` attribute, and `readonly class Station` value model.
+- `src/SolarCalculator.php` — Arrow functions, union types, spaceship `<=>`, `??=`, and heredoc/nowdoc helpers.
+- `templates/dashboard.phtml` — Hybrid HTML5/CSS/PHP observatory dashboard with region filter form.
 - `Makefile` — Verification (`make verify`).
 
 ## Current stage
 
-Stage 1 — PHP 8.3 `Station` model (`declare`, `namespace`, `enum`, `readonly class`, `match`, `?->`, `??`, PHPDoc) and hybrid HTML/PHP dashboard template.
+Stage 2 — PHP 8 attributes (`#[Attribute]`, `#[Route(...)]`, `#[Override]`), `#` line comments, arrow functions, union types, named arguments, `<=>`, `??=`, heredoc/nowdoc, and inline `<?= ... ?>` inside `<option>` attributes.
```

</details>

<details open>
<summary><b>web/solstice/php/src/Station.php</b> <code>(1.6kB +221B: -0 +8)</code></summary>

```diff
@@ -49,5 +49,13 @@
     {
         $short = $this->alias?->trim() ?? $fallback;
         return sprintf('%s (%s)', $this->name !== '' ? $this->name : $short, $this->region->value);
     }
+
+    public function formatSummary(): string
+    {
+        $status = $this->active ? 'online' : 'standby';
+        return <<<INFO
+Station {$this->code}: {$this->name} [{$status}] at {$this->elevationMeters} m
+INFO;
+    }
 }
```

</details>

<details open>
<summary><b>web/solstice/php/templates/dashboard.phtml</b> <code>(2.5kB +0.7kB: -1 +18)</code></summary>

```diff
@@ -1,14 +1,20 @@
 <?php
 declare(strict_types=1);
 
 use Solstice\Observatory\Region;
+use Solstice\Observatory\SolarCalculator;
 use Solstice\Observatory\Station;
 
 $stations = $stations ?? [
     new Station('sutherland', 'Sutherland Dome', Region::South, -32.3801, 20.8106, 1798, true, 'SAAO'),
     new Station('la-palma', 'Roque de los Muchachos', Region::North, 28.7636, -17.8947, 2396, true),
 ];
+$selectedRegion = $selectedRegion ?? null;
+$calculator = new SolarCalculator();
+$visible = $calculator->rankByElevation(
+    $calculator->filterByRegion($stations, region: $selectedRegion),
+);
 $title = $title ?? 'Solstice Observatory Dashboard';
 ?>
 <!DOCTYPE html>
 <html lang="en">

@@ -33,8 +39,19 @@
 </head>
 <body>
   <header>
     <h1><?= htmlspecialchars($title, ENT_QUOTES, 'UTF-8') ?></h1>
+    <form method="get">
+      <label for="region">Region</label>
+      <select id="region" name="region">
+        <option value="">All regions</option>
+        <?php foreach (Region::cases() as $r): ?>
+          <option value="<?= htmlspecialchars($r->value, ENT_QUOTES, 'UTF-8') ?>" <?= $selectedRegion === $r ? 'selected' : '' ?>>
+            <?= htmlspecialchars($r->label(), ENT_QUOTES, 'UTF-8') ?>
+          </option>
+        <?php endforeach; ?>
+      </select>
+    </form>
   </header>
   <main>
     <table>
       <thead>

@@ -46,9 +63,9 @@
           <th>Status</th>
         </tr>
       </thead>
       <tbody>
-      <?php foreach ($stations as $station): ?>
+      <?php foreach ($visible as $station): ?>
         <?php $badgeClass = $station->active ? 'badge-active' : 'badge-idle'; ?>
         <tr>
           <td><?= htmlspecialchars($station->code, ENT_QUOTES, 'UTF-8') ?></td>
           <td><?= htmlspecialchars($station->displayLabel(), ENT_QUOTES, 'UTF-8') ?></td>
```

</details>

<details open>
<summary><b>web/solstice/php/src/SolarCalculator.php</b> <code>(added, +2kB: -0 +82)</code></summary>

```diff
@@ -1,0 +1,82 @@
+<?php
+
+declare(strict_types=1);
+
+namespace Solstice\Observatory;
+
+use Attribute;
+use Override;
+
+# Custom route attribute distinguishing `#[...]` from `#` comments.
+#[Attribute(Attribute::TARGET_CLASS | Attribute::TARGET_METHOD)]
+final readonly class Route
+{
+    /**
+     * @param list<string> $methods Allowed HTTP verbs.
+     */
+    public function __construct(
+        public string $path,
+        public array $methods = ['GET'],
+    ) {
+    }
+}
+
+interface AltitudeProvider
+{
+    public function apparentElevation(Station $station): float;
+}
+
+#[Route('/api/stations', methods: ['GET'])]
+final class SolarCalculator implements AltitudeProvider
+{
+    /** @var array<string, float|int|null> */
+    private array $cache = [];
+
+    #[Override]
+    public function apparentElevation(Station $station, float|int|null $refractionBias = null): float
+    {
+        $bias = $refractionBias ?? 0.034;
+        $key = $station->code;
+        $this->cache[$key] ??= round($station->elevationMeters * 0.001 + $bias, 4);
+        return (float) $this->cache[$key];
+    }
+
+    /**
+     * Sort stations highest-first using arrow function and spaceship `<=>`.
+     *
+     * @param list<Station> $stations
+     * @return list<Station>
+     */
+    public function rankByElevation(array $stations): array
+    {
+        usort(
+            $stations,
+            fn(Station $a, Station $b): int => $b->elevationMeters <=> $a->elevationMeters,
+        );
+        return $stations;
+    }
+
+    /**
+     * Filter stations matching an optional region and return a summary banner.
+     *
+     * @param list<Station> $stations
+     * @return list<Station>
+     */
+    public function filterByRegion(array $stations, ?Region $region = null): array
+    {
+        if ($region === null) {
+            return $stations;
+        }
+        return array_values(array_filter(
+            $stations,
+            fn(Station $s): bool => $s->region === $region,
+        ));
+    }
+
+    public function helpText(): string
+    {
+        return <<<'TXT'
+Solstice elevation estimates include nominal atmospheric refraction.
+TXT;
+    }
+}
```

</details>
