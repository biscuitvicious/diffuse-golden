### Diff Summary

**6 files changed**: **-3** deletions, **+104** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `web/solstice/php/Makefile` | `135B` | -1 | +1 |
| `web/solstice/php/README.md` | `1kB +153B` | -2 | +3 |
| `web/solstice/php/src/SolarCalculator.php` | `2.2kB +135B` | -0 | +5 |
| `web/solstice/php/src/Station.php` | `1.7kB +144B` | -0 | +5 |
| `web/solstice/php/templates/dashboard.phtml` | `2.7kB +195B` | -0 | +6 |
| `web/solstice/php/src/TelemetryExporter.php` | `added, +2.1kB` | -0 | +84 |

<details open>
<summary><b>web/solstice/php/Makefile</b> <code>(135B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 2
+STAGE = 3
 PYTHON ?= python3
 
 .PHONY: verify clean
 
```

</details>

<details open>
<summary><b>web/solstice/php/README.md</b> <code>(1kB +153B: -2 +3)</code></summary>

```diff
@@ -5,10 +5,11 @@
 ## Files
 
 - `src/Station.php` — Backed `Region` enum, `Route` attribute, and `readonly class Station` value model.
 - `src/SolarCalculator.php` — Arrow functions, union types, spaceship `<=>`, `??=`, and heredoc/nowdoc helpers.
-- `templates/dashboard.phtml` — Hybrid HTML5/CSS/PHP observatory dashboard with region filter form.
+- `src/TelemetryExporter.php` — Interface, trait, generator (`yield`), exception handling, and numeric literals.
+- `templates/dashboard.phtml` — Hybrid HTML5/CSS/JS/PHP observatory dashboard with region filter form.
 - `Makefile` — Verification (`make verify`).
 
 ## Current stage
 
-Stage 2 — PHP 8 attributes (`#[Attribute]`, `#[Route(...)]`, `#[Override]`), `#` line comments, arrow functions, union types, named arguments, `<=>`, `??=`, heredoc/nowdoc, and inline `<?= ... ?>` inside `<option>` attributes.
+Stage 3 — `TelemetryFormat` interface, `LogsTelemetry` trait, `yield` generator, `try`/`catch`/`finally`, `self::`/`static::`, `__DIR__`/`__CLASS__`, numeric literals (`0x1F`, `0b1010`, `1_000`, `1.5e-3`), and hybrid `<style>` + `<script>` + PHP dashboard view.
```

</details>

<details open>
<summary><b>web/solstice/php/src/SolarCalculator.php</b> <code>(2.2kB +135B: -0 +5)</code></summary>

```diff
@@ -78,5 +78,10 @@
         return <<<'TXT'
 Solstice elevation estimates include nominal atmospheric refraction.
 TXT;
     }
+
+    public function withinTolerance(float $delta): bool
+    {
+        return abs($delta) <= TelemetryExporter::DRIFT_TOLERANCE;
+    }
 }
```

</details>

<details open>
<summary><b>web/solstice/php/src/Station.php</b> <code>(1.7kB +144B: -0 +5)</code></summary>

```diff
@@ -57,5 +57,10 @@
         return <<<INFO
 Station {$this->code}: {$this->name} [{$status}] at {$this->elevationMeters} m
 INFO;
     }
+
+    public function hasFlag(int $mask = TelemetryExporter::FLAG_MASK): bool
+    {
+        return ($this->elevationMeters & $mask) !== 0;
+    }
 }
```

</details>

<details open>
<summary><b>web/solstice/php/templates/dashboard.phtml</b> <code>(2.7kB +195B: -0 +6)</code></summary>

```diff
@@ -76,6 +76,12 @@
       <?php endforeach; ?>
       </tbody>
     </table>
   </main>
+  <script>
+    const regionSelect = document.getElementById('region');
+    if (regionSelect) {
+      regionSelect.addEventListener('change', () => regionSelect.form?.submit());
+    }
+  </script>
 </body>
 </html>
```

</details>

<details open>
<summary><b>web/solstice/php/src/TelemetryExporter.php</b> <code>(added, +2.1kB: -0 +84)</code></summary>

```diff
@@ -1,0 +1,84 @@
+<?php
+
+declare(strict_types=1);
+
+namespace Solstice\Observatory;
+
+use Generator;
+use RuntimeException;
+
+interface TelemetryFormat
+{
+    public function formatStation(Station $station): string;
+}
+
+trait LogsTelemetry
+{
+    /** @var list<string> */
+    private array $logEntries = [];
+
+    protected function recordLog(string $message): void
+    {
+        $this->logEntries[] = sprintf('[%s] %s', __CLASS__, $message);
+    }
+
+    /** @return list<string> */
+    public function logs(): array
+    {
+        return $this->logEntries;
+    }
+}
+
+final class TelemetryExporter implements TelemetryFormat
+{
+    use LogsTelemetry;
+
+    public const int MAX_BATCH = 1_000;
+    public const int FLAG_MASK = 0x1F;
+    public const int MODE_BITS = 0b1010;
+    public const float DRIFT_TOLERANCE = 1.5e-3;
+
+    public static function outputDirectory(): string
+    {
+        return __DIR__ . '/../var/exports';
+    }
+
+    public static function makeDefault(): static
+    {
+        return new static();
+    }
+
+    public function formatStation(Station $station): string
+    {
+        if ($station->code === '') {
+            throw new RuntimeException('Station code must not be empty');
+        }
+        $escaped = addslashes($station->name);
+        return sprintf("%s\t%s\t%d", $station->code, $escaped, $station->elevationMeters);
+    }
+
+    /**
+     * Stream formatted lines for a batch of stations.
+     *
+     * @param list<Station> $stations
+     * @return Generator<int, string>
+     */
+    public function exportLines(array $stations): Generator
+    {
+        if (count($stations) > self::MAX_BATCH) {
+            throw new RuntimeException('Batch exceeds MAX_BATCH');
+        }
+        try {
+            foreach ($stations as $station) {
+                $line = $this->formatStation($station);
+                $this->recordLog("exported \"{$station->code}\"");
+                yield $line;
+            }
+        } catch (RuntimeException $err) {
+            $this->recordLog('export failed: ' . $err->getMessage());
+            throw $err;
+        } finally {
+            $this->recordLog('batch finalized in ' . static::outputDirectory());
+        }
+    }
+}
```

</details>
