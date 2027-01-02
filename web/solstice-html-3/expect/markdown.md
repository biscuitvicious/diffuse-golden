### Diff Summary

**6 files changed**: **-31** deletions, **+198** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `web/solstice/html/Makefile` | `201B` | -1 | +1 |
| `web/solstice/html/README.md` | `1kB +140B` | -4 | +5 |
| `web/solstice/html/index.html` | `16kB +3.6kB` | -15 | +132 |
| `web/solstice/html/assets/compass.svg` | `1.2kB +121B` | -5 | +10 |
| `web/solstice/html/assets/dial.svg` | `1.2kB +185B` | -6 | +13 |
| `web/solstice/html/assets/twilight-band.svg` | `added, +1.6kB` | -0 | +37 |

<details open>
<summary><b>web/solstice/html/Makefile</b> <code>(201B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 2
+STAGE = 3
 PYTHON ?= python3
 PORT ?= 8081
 
 .PHONY: verify serve clean
```

</details>

<details open>
<summary><b>web/solstice/html/README.md</b> <code>(1kB +140B: -4 +5)</code></summary>

```diff
@@ -3,12 +3,13 @@
 Single-page HTML5 solar clock and daylight calculator exercising inline CSS, embedded JavaScript, embedded JSON, DOM event handlers, and SVG assets with embedded `<style>` blocks.
 
 ## Files
 
-- `index.html` — Single-page application with inline `<style>`, `style="..."`, inline `<svg>`, DOM event handlers, JSDoc-annotated `<script>`, single-line `<script>`, and embedded JSON catalog.
-- `assets/dial.svg` — Solar elevation dial SVG with embedded `<style>` rules and degree ticks.
-- `assets/compass.svg` — Azimuth compass rose SVG with embedded `<style>` rules and inline needle styles.
+- `index.html` — Single-page application with inline `<style>`, `style="..."`, inline `<svg>`, DOM event handlers, JSDoc-annotated `<script>`, single-line `<script>`, JSON-LD, importmap, ES module, and plain text note.
+- `assets/dial.svg` — Theme-adaptive solar elevation dial SVG with `currentColor` and embedded `<style>`.
+- `assets/compass.svg` — Theme-adaptive azimuth compass rose SVG with `currentColor` and embedded `<style>`.
+- `assets/twilight-band.svg` — Twilight phase band SVG with embedded `<style>` and inline gradient stop styles.
 - `Makefile` — Verification (`make verify`) and local preview (`make serve`).
 
 ## Current stage
 
-Stage 2 — interactive solar math, DOM event handlers (`onchange`, `oninput`, `onclick`, `onsubmit`, `onkeydown`), inline SVG arc, and compass asset.
+Stage 3 — theme switcher (`light`/`dark`/`dusk`), OKLCH probe, JSON-LD, importmap, ES module, plain-text script, and twilight band SVG.
```

</details>

<details open>
<summary><b>web/solstice/html/index.html</b> <code>(16kB +3.6kB: -15 +132)</code></summary>

```diff
@@ -1,14 +1,14 @@
 <!DOCTYPE html>
-<html lang="en">
+<html lang="en" data-theme="light">
 <head>
   <meta charset="utf-8">
   <meta name="viewport" content="width=device-width, initial-scale=1">
   <title>Solstice &mdash; Solar Clock &amp; Daylight Calculator</title>
   <style>
     /*
-     * Solstice Stage 2 styles: design tokens, responsive layout,
-     * interactive controls, and focus indicators.
+     * Solstice Stage 3 styles: semantic theme tokens, dark/dusk themes,
+     * OKLCH support probe, pulse animation, and reduced-motion guard.
      */
     :root {
       --sun-gold: #f59e0b;
       --sun-amber: #b45309;

@@ -19,8 +19,44 @@
       --border: #cbd5e1;
       --elevation-deg: 38;
     }
 
+    [data-theme="dark"] {
+      --sun-gold: #fbbf24;
+      --sun-amber: #f59e0b;
+      --horizon-ink: #f1f5f9;
+      --muted-ink: #94a3b8;
+      --canvas: #0f172a;
+      --surface: #1e293b;
+      --border: #334155;
+    }
+
+    [data-theme="dusk"] {
+      --sun-gold: #fb923c;
+      --sun-amber: #ea580c;
+      --horizon-ink: #fef3c7;
+      --muted-ink: #d6bcfa;
+      --canvas: #1f1635;
+      --surface: #2d1f4e;
+      --border: #4c3575;
+    }
+
+    @supports (color: oklch(0% 0 0)) {
+      [data-theme="dusk"] {
+        --sun-gold: oklch(76% 0.16 55);
+      }
+    }
+
+    @keyframes sun-pulse {
+      0%,
+      100% {
+        opacity: 1;
+      }
+      50% {
+        opacity: 0.72;
+      }
+    }
+
     body {
       font-family: Georgia, "Times New Roman", serif;
       background-color: var(--canvas);
       color: var(--horizon-ink);

@@ -44,8 +80,23 @@
       gap: 1rem;
       flex-wrap: wrap;
     }
 
+    .theme-bar {
+      display: flex;
+      align-items: center;
+      gap: 0.4rem;
+    }
+
+    .swatch {
+      display: inline-block;
+      width: 0.75rem;
+      height: 0.75rem;
+      border-radius: 50%;
+      vertical-align: middle;
+      margin-right: 0.25rem;
+    }
+
     .grid {
       display: grid;
       grid-template-columns: repeat(auto-fit, minmax(17rem, 1fr));
       gap: 1rem;

@@ -102,9 +153,9 @@
     }
 
     .daylight-track {
       height: 0.75rem;
-      background-color: #e2e8f0;
+      background-color: var(--border);
       border-radius: 999px;
       overflow: hidden;
     }
 

@@ -113,8 +164,12 @@
       width: var(--pct, 50%);
       background-color: var(--sun-gold);
     }
 
+    .sun-live {
+      animation: sun-pulse 4s ease-in-out infinite;
+    }
+
     table {
       width: 100%;
       border-collapse: collapse;
     }

@@ -122,9 +177,15 @@
     th,
     td {
       text-align: left;
       padding: 0.5rem 0.6rem;
-      border-bottom: 1px solid #e2e8f0;
+      border-bottom: 1px solid var(--border);
+    }
+
+    @media (prefers-reduced-motion: reduce) {
+      .sun-live {
+        animation: none;
+      }
     }
 
     @media (max-width: 640px) {
       body {

@@ -132,20 +193,50 @@
       }
     }
   </style>
   <style>.sr-only { position: absolute; width: 1px; height: 1px; overflow: hidden; }</style>
+
+  <script type="application/ld+json">
+    {
+      "@context": "https://schema.org",
+      "@type": "WebApplication",
+      "name": "Solstice Solar Clock",
+      "applicationCategory": "UtilityApplication",
+      "operatingSystem": "Any",
+      "description": "Offline solar elevation and daylight duration calculator."
+    }
+  </script>
+
+  <script type="importmap">
+    {
+      "imports": {
+        "solstice/telemetry": "./js/telemetry.js"
+      }
+    }
+  </script>
 </head>
 <body>
   <div class="shell">
     <header>
       <div style="display: flex; align-items: center; gap: 1rem;">
         <img src="assets/dial.svg" alt="Solstice solar elevation dial" width="64" height="64" style="flex-shrink: 0;">
         <div>
-          <h1 style="margin: 0; font-size: 1.75rem; color: #0f172a;">Solstice</h1>
+          <h1 style="margin: 0; font-size: 1.75rem;">Solstice</h1>
           <p style="margin: 0.25rem 0 0; color: var(--muted-ink);">Interactive solar clock &amp; daylight calculator</p>
         </div>
       </div>
-      <img src="assets/compass.svg" alt="Azimuth compass rose" width="56" height="56" style="flex-shrink: 0;">
+      <div class="theme-bar" role="group" aria-label="Color theme">
+        <button type="button" onclick="setTheme('light')">
+          <span class="swatch" style="--swatch: #f8f5ef; background-color: var(--swatch); border: 1px solid #94a3b8;"></span>Light
+        </button>
+        <button type="button" onclick="setTheme('dark')">
+          <span class="swatch" style="--swatch: #1e293b; background-color: var(--swatch); border: 1px solid #475569;"></span>Dark
+        </button>
+        <button type="button" onclick="setTheme('dusk')">
+          <span class="swatch" style="--swatch: #2d1f4e; background-color: var(--swatch); border: 1px solid #fb923c;"></span>Dusk
+        </button>
+        <img src="assets/compass.svg" alt="Azimuth compass rose" width="48" height="48" style="flex-shrink: 0; margin-left: 0.5rem;">
+      </div>
     </header>
 
     <main>
       <section class="card" aria-labelledby="controls-title">

@@ -162,35 +253,41 @@
           <label>
             Custom coord
             <input id="coord-input" type="text" placeholder="51.48 N" style="width: 8rem;">
           </label>
-          <button type="submit" style="background-color: #fef3c7; border-color: #d97706;">Apply</button>
+          <button type="submit" style="background-color: var(--sun-gold); color: #0f172a; border-color: var(--sun-amber);">Apply</button>
           <button type="button" onclick="resetToNow()">Today</button>
         </form>
         <p id="coord-status" style="margin: 0.5rem 0 0; font-size: 0.85rem; color: var(--muted-ink);"></p>
       </section>
 
       <div class="grid">
         <section class="card" aria-labelledby="readout-title">
           <h2 id="readout-title" style="margin: 0 0 0.75rem; font-size: 1.2rem;">Current Daylight Readout</h2>
-          <p id="summary" style="margin: 0 0 0.75rem; color: #334155;">Loading station data&hellip;</p>
+          <p id="summary" style="margin: 0 0 0.75rem;">Loading station data&hellip;</p>
           <div class="daylight-track" aria-hidden="true">
             <div id="daylight-bar" class="daylight-fill" style="--pct: 54%; background-color: var(--sun-gold);"></div>
           </div>
           <p id="metrics" style="margin: 0.75rem 0 0; font-size: 0.9rem; color: var(--muted-ink);"></p>
+          <p id="telemetry" style="margin: 0.35rem 0 0; font-size: 0.8rem; color: var(--muted-ink); font-family: ui-monospace, monospace;"></p>
         </section>
 
         <section class="card" aria-labelledby="arc-title">
           <h2 id="arc-title" style="margin: 0 0 0.5rem; font-size: 1.2rem;">Solar Arc</h2>
           <svg id="sun-arc" viewBox="0 0 240 110" width="100%" height="110" role="img" aria-label="Solar path arc above horizon">
             <line x1="16" y1="88" x2="224" y2="88" style="stroke: #64748b; stroke-width: 1.5; stroke-dasharray: 4 3;" />
-            <path d="M 28 88 A 92 72 0 0 1 212 88" fill="none" style="stroke: #e2e8f0; stroke-width: 4;" />
-            <path id="sun-progress" d="M 28 88 A 92 72 0 0 1 212 88" fill="none" style="stroke: #f59e0b; stroke-width: 4; stroke-dasharray: 280; stroke-dashoffset: 96;" />
-            <circle id="sun-marker" cx="152" cy="28" r="8" style="fill: var(--sun-gold); stroke: var(--sun-amber); stroke-width: 2;" />
+            <path d="M 28 88 A 92 72 0 0 1 212 88" fill="none" style="stroke: var(--border); stroke-width: 4;" />
+            <path id="sun-progress" d="M 28 88 A 92 72 0 0 1 212 88" fill="none" style="stroke: var(--sun-gold); stroke-width: 4; stroke-dasharray: 280; stroke-dashoffset: 96;" />
+            <circle id="sun-marker" class="sun-live" cx="152" cy="28" r="8" style="fill: var(--sun-gold); stroke: var(--sun-amber); stroke-width: 2;" />
           </svg>
         </section>
       </div>
 
+      <section class="card" aria-labelledby="twilight-title">
+        <h2 id="twilight-title" style="margin: 0 0 0.5rem; font-size: 1.2rem;">Twilight Phase Bands</h2>
+        <img src="assets/twilight-band.svg" alt="Solar twilight phase band diagram" style="width: 100%; height: auto; display: block; border-radius: 0.35rem;">
+      </section>
+
       <section class="card" aria-labelledby="stations-title">
         <h2 id="stations-title" style="margin: 0 0 0.75rem; font-size: 1.2rem;">Observatory Stations</h2>
         <table>
           <thead>

@@ -205,14 +302,19 @@
         </table>
       </section>
     </main>
 
-    <footer style="margin-top: 1.5rem; font-size: 0.9rem; color: #64748b;">
-      <p style="margin: 0;">Offline solar reference &middot; Solstice Stage 2</p>
+    <footer style="margin-top: 1.5rem; font-size: 0.9rem; color: var(--muted-ink);">
+      <p style="margin: 0;">Offline solar reference &middot; Solstice Stage 3</p>
     </footer>
   </div>
 
-  <script>window.SOLSTICE_BUILD = "stage-2";</script>
+  <script>window.SOLSTICE_BUILD = "stage-3";</script>
+
+  <script type="text/plain" id="ephemeris-note">
+    Note: Declination uses the sinusoidal approximation 23.44 * sin(2*pi/365 * (doy - 81)).
+    Civil twilight ends at -6 deg, nautical at -12 deg, astronomical at -18 deg.
+  </script>
 
   <script type="application/json" id="station-catalog">
     [
       { "id": "meridian", "name": "Meridian", "lat": 51.48, "tz": "UTC" },

@@ -229,8 +331,12 @@
     let activeLat = stations[0].lat;
     let activeLabel = stations[0].name;
     let activeDate = new Date();
 
+    function setTheme(name) {
+      document.documentElement.setAttribute("data-theme", name);
+    }
+
     /**
      * Compute the 1-indexed day of the year for a calendar date.
      * @param {Date} date
      * @returns {number}

@@ -381,6 +487,17 @@
 
     populateSelect();
     render();
   </script>
+
+  <script type="module">
+    export const formatTelemetry = (station, build) =>
+      `telemetry: ${station.id} (${station.tz}) \u00b7 build=${build}`;
+
+    const el = document.getElementById("telemetry");
+    const first = JSON.parse(document.getElementById("station-catalog").textContent)[0];
+    if (el && first) {
+      el.textContent = formatTelemetry(first, window.SOLSTICE_BUILD ?? "dev");
+    }
+  </script>
 </body>
 </html>
```

</details>

<details open>
<summary><b>web/solstice/html/assets/compass.svg</b> <code>(1.2kB +121B: -5 +10)</code></summary>

```diff
@@ -1,23 +1,28 @@
 <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 120" width="120" height="120">
   <style>
-    /* Azimuth compass rose */
+    /* Azimuth compass rose (theme-adaptive) */
+    :root {
+      color: #334155;
+      --north: #dc2626;
+    }
     .rose-ring {
       fill: #f8fafc;
-      stroke: #334155;
+      stroke: currentColor;
       stroke-width: 2;
     }
     .cardinal {
       font-family: ui-monospace, SFMono-Regular, monospace;
       font-size: 11px;
-      fill: #1e293b;
+      fill: currentColor;
       text-anchor: middle;
     }
     .needle-north {
-      fill: #dc2626;
+      fill: var(--north);
     }
     .needle-south {
-      fill: #64748b;
+      fill: currentColor;
+      opacity: 0.6;
     }
   </style>
   <circle class="rose-ring" cx="60" cy="60" r="52" />
   <line x1="60" y1="22" x2="60" y2="98" style="stroke: #cbd5e1; stroke-width: 1;" />
```

</details>

<details open>
<summary><b>web/solstice/html/assets/dial.svg</b> <code>(1.2kB +185B: -6 +13)</code></summary>

```diff
@@ -1,24 +1,31 @@
 <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 120" width="120" height="120">
   <style>
-    /* Solar elevation dial */
+    /* Solar elevation dial (theme-adaptive) */
+    :root {
+      color: #334155;
+      --accent: #f59e0b;
+      --accent-deep: #b45309;
+    }
     .dial-ring {
       fill: #fffbeb;
-      stroke: #334155;
+      stroke: currentColor;
       stroke-width: 2;
     }
     .horizon {
-      stroke: #64748b;
+      stroke: currentColor;
       stroke-width: 1.5;
       stroke-dasharray: 4 3;
+      opacity: 0.7;
     }
     .tick {
-      stroke: #94a3b8;
+      stroke: currentColor;
       stroke-width: 1.25;
+      opacity: 0.55;
     }
     .sun-disk {
-      fill: #f59e0b;
-      stroke: #b45309;
+      fill: var(--accent);
+      stroke: var(--accent-deep);
       stroke-width: 1.5;
     }
   </style>
   <circle class="dial-ring" cx="60" cy="60" r="54" />
```

</details>

<details open>
<summary><b>web/solstice/html/assets/twilight-band.svg</b> <code>(added, +1.6kB: -0 +37)</code></summary>

```diff
@@ -1,0 +1,37 @@
+<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 640 72" width="640" height="72">
+  <style>
+    /* Twilight phase bands */
+    .label {
+      font-family: ui-monospace, SFMono-Regular, monospace;
+      font-size: 11px;
+      fill: #f8fafc;
+      text-anchor: middle;
+    }
+    .divider {
+      stroke: #ffffff;
+      stroke-width: 1;
+      opacity: 0.4;
+    }
+  </style>
+  <defs>
+    <linearGradient id="sky-band" x1="0%" y1="0%" x2="100%" y2="0%">
+      <stop offset="0%" style="stop-color: #0f172a; stop-opacity: 1;" />
+      <stop offset="22%" style="stop-color: #1e3a8a; stop-opacity: 1;" />
+      <stop offset="40%" style="stop-color: #ea580c; stop-opacity: 0.95;" />
+      <stop offset="50%" style="stop-color: #fde047; stop-opacity: 1;" />
+      <stop offset="60%" style="stop-color: #ea580c; stop-opacity: 0.95;" />
+      <stop offset="78%" style="stop-color: #1e3a8a; stop-opacity: 1;" />
+      <stop offset="100%" style="stop-color: #0f172a; stop-opacity: 1;" />
+    </linearGradient>
+  </defs>
+  <rect x="0" y="0" width="640" height="72" rx="6" fill="url(#sky-band)" />
+  <line class="divider" x1="128" y1="8" x2="128" y2="64" />
+  <line class="divider" x1="224" y1="8" x2="224" y2="64" />
+  <line class="divider" x1="416" y1="8" x2="416" y2="64" />
+  <line class="divider" x1="512" y1="8" x2="512" y2="64" />
+  <text class="label" x="64" y="40">Night</text>
+  <text class="label" x="176" y="40">Astro (-18&#176;)</text>
+  <text class="label" x="320" y="40" style="fill: #0f172a;">Daylight</text>
+  <text class="label" x="464" y="40">Astro (-18&#176;)</text>
+  <text class="label" x="576" y="40">Night</text>
+</svg>
```

</details>
