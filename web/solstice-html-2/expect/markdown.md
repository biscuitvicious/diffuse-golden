### Diff Summary

**5 files changed**: **-26** deletions, **+306** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `web/solstice/html/Makefile` | `201B` | -1 | +1 |
| `web/solstice/html/README.md` | `0.8kB +248B` | -3 | +4 |
| `web/solstice/html/index.html` | `13kB +8kB` | -22 | +261 |
| `web/solstice/html/assets/dial.svg` | `1kB +294B` | -0 | +8 |
| `web/solstice/html/assets/compass.svg` | `added, +1.1kB` | -0 | +32 |

<details open>
<summary><b>web/solstice/html/Makefile</b> <code>(201B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 1
+STAGE = 2
 PYTHON ?= python3
 PORT ?= 8081
 
 .PHONY: verify serve clean
```

</details>

<details open>
<summary><b>web/solstice/html/README.md</b> <code>(0.8kB +248B: -3 +4)</code></summary>

```diff
@@ -3,11 +3,12 @@
 Single-page HTML5 solar clock and daylight calculator exercising inline CSS, embedded JavaScript, embedded JSON, DOM event handlers, and SVG assets with embedded `<style>` blocks.
 
 ## Files
 
-- `index.html` — Single-page application with inline `<style>`, `style="..."`, `<script>`, and embedded JSON catalog.
-- `assets/dial.svg` — Solar elevation dial SVG with embedded `<style>` rules.
+- `index.html` — Single-page application with inline `<style>`, `style="..."`, inline `<svg>`, DOM event handlers, JSDoc-annotated `<script>`, single-line `<script>`, and embedded JSON catalog.
+- `assets/dial.svg` — Solar elevation dial SVG with embedded `<style>` rules and degree ticks.
+- `assets/compass.svg` — Azimuth compass rose SVG with embedded `<style>` rules and inline needle styles.
 - `Makefile` — Verification (`make verify`) and local preview (`make serve`).
 
 ## Current stage
 
-Stage 1 — single-page baseline with inline CSS, JavaScript, JSON station catalog, and SVG dial asset.
+Stage 2 — interactive solar math, DOM event handlers (`onchange`, `oninput`, `onclick`, `onsubmit`, `onkeydown`), inline SVG arc, and compass asset.
```

</details>

<details open>
<summary><b>web/solstice/html/index.html</b> <code>(13kB +8kB: -22 +261)</code></summary>

```diff
@@ -4,36 +4,104 @@
   <meta charset="utf-8">
   <meta name="viewport" content="width=device-width, initial-scale=1">
   <title>Solstice &mdash; Solar Clock &amp; Daylight Calculator</title>
   <style>
+    /*
+     * Solstice Stage 2 styles: design tokens, responsive layout,
+     * interactive controls, and focus indicators.
+     */
+    :root {
+      --sun-gold: #f59e0b;
+      --sun-amber: #b45309;
+      --horizon-ink: #1e293b;
+      --muted-ink: #475569;
+      --canvas: #f8f5ef;
+      --surface: #ffffff;
+      --border: #cbd5e1;
+      --elevation-deg: 38;
+    }
+
     body {
       font-family: Georgia, "Times New Roman", serif;
-      background-color: #f8f5ef;
-      color: #1e293b;
+      background-color: var(--canvas);
+      color: var(--horizon-ink);
       margin: 0;
       padding: 2rem 1.25rem;
       line-height: 1.5;
     }
 
     .shell {
-      max-width: 56rem;
+      max-width: 60rem;
       margin: 0 auto;
     }
 
     header {
-      border-bottom: 1px solid #cbd5e1;
+      border-bottom: 1px solid var(--border);
       padding-bottom: 1rem;
       margin-bottom: 1.5rem;
+      display: flex;
+      align-items: center;
+      justify-content: space-between;
+      gap: 1rem;
+      flex-wrap: wrap;
+    }
+
+    .grid {
+      display: grid;
+      grid-template-columns: repeat(auto-fit, minmax(17rem, 1fr));
+      gap: 1rem;
+      margin-bottom: 1rem;
     }
 
     .card {
-      background-color: #ffffff;
-      border: 1px solid #e2e8f0;
+      background-color: var(--surface);
+      border: 1px solid var(--border);
       border-radius: 0.5rem;
       padding: 1.25rem;
       margin-bottom: 1rem;
     }
 
+    .grid .card {
+      margin-bottom: 0;
+    }
+
+    .controls {
+      display: flex;
+      flex-wrap: wrap;
+      gap: 0.75rem;
+      align-items: end;
+    }
+
+    .controls label {
+      display: flex;
+      flex-direction: column;
+      gap: 0.25rem;
+      font-size: 0.9rem;
+      color: var(--muted-ink);
+    }
+
+    input,
+    select,
+    button {
+      font: inherit;
+      padding: 0.4rem 0.6rem;
+      border: 1px solid var(--border);
+      border-radius: 0.35rem;
+      background-color: var(--surface);
+      color: var(--horizon-ink);
+    }
+
+    button {
+      cursor: pointer;
+    }
+
+    button:focus-visible,
+    input:focus-visible,
+    select:focus-visible {
+      outline: 2px solid var(--sun-amber);
+      outline-offset: 2px;
+    }
+
     .daylight-track {
       height: 0.75rem;
       background-color: #e2e8f0;
       border-radius: 999px;

@@ -42,9 +110,9 @@
 
     .daylight-fill {
       height: 100%;
       width: var(--pct, 50%);
-      background-color: #f59e0b;
+      background-color: var(--sun-gold);
     }
 
     table {
       width: 100%;

@@ -56,37 +124,81 @@
       text-align: left;
       padding: 0.5rem 0.6rem;
       border-bottom: 1px solid #e2e8f0;
     }
+
+    @media (max-width: 640px) {
+      body {
+        padding: 1rem 0.75rem;
+      }
+    }
   </style>
   <style>.sr-only { position: absolute; width: 1px; height: 1px; overflow: hidden; }</style>
 </head>
 <body>
   <div class="shell">
-    <header style="display: flex; align-items: center; gap: 1rem;">
-      <img src="assets/dial.svg" alt="Solstice solar elevation dial" width="64" height="64" style="flex-shrink: 0;">
-      <div>
-        <h1 style="margin: 0; font-size: 1.75rem; color: #0f172a;">Solstice</h1>
-        <p style="margin: 0.25rem 0 0; color: #475569;">Solar clock &amp; daylight calculator</p>
+    <header>
+      <div style="display: flex; align-items: center; gap: 1rem;">
+        <img src="assets/dial.svg" alt="Solstice solar elevation dial" width="64" height="64" style="flex-shrink: 0;">
+        <div>
+          <h1 style="margin: 0; font-size: 1.75rem; color: #0f172a;">Solstice</h1>
+          <p style="margin: 0.25rem 0 0; color: var(--muted-ink);">Interactive solar clock &amp; daylight calculator</p>
+        </div>
       </div>
+      <img src="assets/compass.svg" alt="Azimuth compass rose" width="56" height="56" style="flex-shrink: 0;">
     </header>
 
     <main>
-      <section class="card" aria-labelledby="readout-title">
-        <h2 id="readout-title" style="margin: 0 0 0.75rem; font-size: 1.2rem;">Current Daylight Readout</h2>
-        <p id="summary" style="margin: 0 0 0.75rem; color: #334155;">Loading station data&hellip;</p>
-        <div class="daylight-track" aria-hidden="true">
-          <div id="daylight-bar" class="daylight-fill" style="--pct: 54%; background-color: #f59e0b;"></div>
-        </div>
+      <section class="card" aria-labelledby="controls-title">
+        <h2 id="controls-title" style="margin: 0 0 0.75rem; font-size: 1.2rem;">Observer Controls</h2>
+        <form class="controls" onsubmit="return applyCustomCoordinate(event)">
+          <label>
+            Station
+            <select id="station-select" onchange="selectStation(this.value)"></select>
+          </label>
+          <label>
+            Latitude (&deg;)
+            <input id="lat-range" type="range" min="-66" max="66" step="0.5" value="51.48" oninput="updateLatitude(this.value)" onkeydown="handleDialKey(event)">
+          </label>
+          <label>
+            Custom coord
+            <input id="coord-input" type="text" placeholder="51.48 N" style="width: 8rem;">
+          </label>
+          <button type="submit" style="background-color: #fef3c7; border-color: #d97706;">Apply</button>
+          <button type="button" onclick="resetToNow()">Today</button>
+        </form>
+        <p id="coord-status" style="margin: 0.5rem 0 0; font-size: 0.85rem; color: var(--muted-ink);"></p>
       </section>
 
+      <div class="grid">
+        <section class="card" aria-labelledby="readout-title">
+          <h2 id="readout-title" style="margin: 0 0 0.75rem; font-size: 1.2rem;">Current Daylight Readout</h2>
+          <p id="summary" style="margin: 0 0 0.75rem; color: #334155;">Loading station data&hellip;</p>
+          <div class="daylight-track" aria-hidden="true">
+            <div id="daylight-bar" class="daylight-fill" style="--pct: 54%; background-color: var(--sun-gold);"></div>
+          </div>
+          <p id="metrics" style="margin: 0.75rem 0 0; font-size: 0.9rem; color: var(--muted-ink);"></p>
+        </section>
+
+        <section class="card" aria-labelledby="arc-title">
+          <h2 id="arc-title" style="margin: 0 0 0.5rem; font-size: 1.2rem;">Solar Arc</h2>
+          <svg id="sun-arc" viewBox="0 0 240 110" width="100%" height="110" role="img" aria-label="Solar path arc above horizon">
+            <line x1="16" y1="88" x2="224" y2="88" style="stroke: #64748b; stroke-width: 1.5; stroke-dasharray: 4 3;" />
+            <path d="M 28 88 A 92 72 0 0 1 212 88" fill="none" style="stroke: #e2e8f0; stroke-width: 4;" />
+            <path id="sun-progress" d="M 28 88 A 92 72 0 0 1 212 88" fill="none" style="stroke: #f59e0b; stroke-width: 4; stroke-dasharray: 280; stroke-dashoffset: 96;" />
+            <circle id="sun-marker" cx="152" cy="28" r="8" style="fill: var(--sun-gold); stroke: var(--sun-amber); stroke-width: 2;" />
+          </svg>
+        </section>
+      </div>
+
       <section class="card" aria-labelledby="stations-title">
         <h2 id="stations-title" style="margin: 0 0 0.75rem; font-size: 1.2rem;">Observatory Stations</h2>
         <table>
           <thead>
             <tr>
               <th scope="col">Station</th>
               <th scope="col">Latitude</th>
+              <th scope="col">Noon Elevation</th>
               <th scope="col">Daylight (h)</th>
             </tr>
           </thead>
           <tbody id="station-rows"></tbody>

@@ -94,12 +206,14 @@
       </section>
     </main>
 
     <footer style="margin-top: 1.5rem; font-size: 0.9rem; color: #64748b;">
-      <p style="margin: 0;">Offline solar reference &middot; Solstice Stage 1</p>
+      <p style="margin: 0;">Offline solar reference &middot; Solstice Stage 2</p>
     </footer>
   </div>
 
+  <script>window.SOLSTICE_BUILD = "stage-2";</script>
+
   <script type="application/json" id="station-catalog">
     [
       { "id": "meridian", "name": "Meridian", "lat": 51.48, "tz": "UTC" },
       { "id": "lapalma", "name": "La Palma", "lat": 28.76, "tz": "WET" },

@@ -109,39 +223,164 @@
 
   <script>
     const catalogEl = document.getElementById("station-catalog");
     const stations = JSON.parse(catalogEl.textContent);
+    const COORD_PATTERN = /^([+-]?\d+(?:\.\d+)?)\s*([NS])?$/i;
 
+    let activeLat = stations[0].lat;
+    let activeLabel = stations[0].name;
+    let activeDate = new Date();
+
+    /**
+     * Compute the 1-indexed day of the year for a calendar date.
+     * @param {Date} date
+     * @returns {number}
+     */
     function dayOfYear(date) {
       const start = new Date(date.getFullYear(), 0, 0);
       return Math.floor((date - start) / 86400000);
     }
 
+    /**
+     * Estimate solar declination in degrees for a day of year.
+     * @param {number} doy
+     * @returns {number}
+     */
+    function solarDeclination(doy) {
+      return 23.44 * Math.sin(((2 * Math.PI) / 365) * (doy - 81));
+    }
+
+    /**
+     * Compute total daylight duration in hours at a latitude.
+     * @param {number} latDeg
+     * @param {number} doy
+     * @returns {number}
+     */
     function daylightHours(latDeg, doy) {
-      const decl = 23.44 * Math.sin(((2 * Math.PI) / 365) * (doy - 81));
+      const decl = solarDeclination(doy);
       const latRad = (latDeg * Math.PI) / 180;
       const declRad = (decl * Math.PI) / 180;
       const cosH = Math.max(-1, Math.min(1, -Math.tan(latRad) * Math.tan(declRad)));
       return (2 * Math.acos(cosH) * 12) / Math.PI;
     }
 
+    /**
+     * Compute solar noon elevation angle in degrees.
+     * @param {number} latDeg
+     * @param {number} doy
+     * @returns {number}
+     */
+    function noonElevation(latDeg, doy) {
+      const decl = solarDeclination(doy);
+      return Math.max(0, 90 - Math.abs(latDeg - decl));
+    }
+
+    function updateArc(elevationDeg, fraction) {
+      const progress = document.getElementById("sun-progress");
+      const marker = document.getElementById("sun-marker");
+      const offset = Math.round(280 * (1 - fraction));
+      progress.style.strokeDashoffset = String(offset);
+      const angle = Math.PI * (1 - fraction);
+      const cx = 120 + 92 * Math.cos(angle);
+      const cy = 88 - 72 * Math.sin(angle);
+      marker.setAttribute("cx", cx.toFixed(1));
+      marker.setAttribute("cy", cy.toFixed(1));
+      document.documentElement.style.setProperty("--elevation-deg", elevationDeg.toFixed(1));
+    }
+
+    function populateSelect() {
+      const sel = document.getElementById("station-select");
+      sel.innerHTML = "";
+      stations.forEach((st) => {
+        const opt = document.createElement("option");
+        opt.value = st.id;
+        opt.textContent = st.name + " (" + st.tz + ")";
+        sel.appendChild(opt);
+      });
+    }
+
+    function selectStation(id) {
+      const st = stations.find((item) => item.id === id);
+      if (!st) return;
+      activeLat = st.lat;
+      activeLabel = st.name;
+      document.getElementById("lat-range").value = String(st.lat);
+      render();
+    }
+
+    function updateLatitude(rawVal) {
+      activeLat = Math.max(-66, Math.min(66, Number(rawVal)));
+      activeLabel = "Custom (" + activeLat.toFixed(1) + "\u00b0)";
+      render();
+    }
+
+    function handleDialKey(event) {
+      if (event.key === "ArrowRight" || event.key === "ArrowUp") {
+        updateLatitude(Math.min(66, activeLat + 1));
+      } else if (event.key === "ArrowLeft" || event.key === "ArrowDown") {
+        updateLatitude(Math.max(-66, activeLat - 1));
+      }
+    }
+
+    function applyCustomCoordinate(event) {
+      event.preventDefault();
+      const raw = document.getElementById("coord-input").value.trim();
+      const status = document.getElementById("coord-status");
+      const match = COORD_PATTERN.exec(raw);
+      if (!match) {
+        status.textContent = "Enter a latitude like 51.48 N or -32.38.";
+        return false;
+      }
+      let deg = parseFloat(match[1]);
+      if (match[2] && match[2].toUpperCase() === "S") {
+        deg = -Math.abs(deg);
+      }
+      if (deg < -66 || deg > 66) {
+        status.textContent = "Latitude must be between -66 and 66 degrees.";
+        return false;
+      }
+      activeLat = deg;
+      activeLabel = "Custom (" + deg.toFixed(2) + "\u00b0)";
+      document.getElementById("lat-range").value = String(deg);
+      status.textContent = "Applied latitude " + deg.toFixed(2) + "\u00b0.";
+      render();
+      return false;
+    }
+
+    function resetToNow() {
+      activeDate = new Date();
+      selectStation(stations[0].id);
+      document.getElementById("station-select").value = stations[0].id;
+      document.getElementById("coord-status").textContent = "Reset to today.";
+    }
+
     function render() {
-      const doy = dayOfYear(new Date());
+      const doy = dayOfYear(activeDate);
       const rows = document.getElementById("station-rows");
       rows.innerHTML = "";
       stations.forEach((st) => {
         const hrs = daylightHours(st.lat, doy);
+        const elev = noonElevation(st.lat, doy);
         const tr = document.createElement("tr");
-        tr.innerHTML = "<td>" + st.name + "</td><td>" + st.lat.toFixed(2) + "&deg;</td><td>" + hrs.toFixed(2) + " h</td>";
+        tr.innerHTML =
+          "<td>" + st.name + "</td>" +
+          "<td>" + st.lat.toFixed(2) + "&deg;</td>" +
+          "<td>" + elev.toFixed(1) + "&deg;</td>" +
+          "<td>" + hrs.toFixed(2) + " h</td>";
         rows.appendChild(tr);
       });
-      const first = stations[0];
-      const hrs = daylightHours(first.lat, doy);
+      const hrs = daylightHours(activeLat, doy);
+      const elev = noonElevation(activeLat, doy);
       const pct = Math.round((hrs / 24) * 100);
-      document.getElementById("summary").textContent = first.name + ": " + hrs.toFixed(2) + " hours of daylight today.";
+      document.getElementById("summary").textContent =
+        activeLabel + ": " + hrs.toFixed(2) + " hours of daylight today.";
+      document.getElementById("metrics").textContent =
+        "Noon elevation: " + elev.toFixed(1) + "\u00b0 \u00b7 Day fraction: " + pct + "%";
       document.getElementById("daylight-bar").style.setProperty("--pct", pct + "%");
+      updateArc(elev, Math.min(1, Math.max(0.05, elev / 90)));
     }
 
+    populateSelect();
     render();
   </script>
 </body>
 </html>
```

</details>

<details open>
<summary><b>web/solstice/html/assets/dial.svg</b> <code>(1kB +294B: -0 +8)</code></summary>

```diff
@@ -10,15 +10,23 @@
       stroke: #64748b;
       stroke-width: 1.5;
       stroke-dasharray: 4 3;
     }
+    .tick {
+      stroke: #94a3b8;
+      stroke-width: 1.25;
+    }
     .sun-disk {
       fill: #f59e0b;
       stroke: #b45309;
       stroke-width: 1.5;
     }
   </style>
   <circle class="dial-ring" cx="60" cy="60" r="54" />
+  <line class="tick" x1="60" y1="8" x2="60" y2="18" />
+  <line class="tick" x1="22" y1="30" x2="29" y2="37" />
+  <line class="tick" x1="98" y1="30" x2="91" y2="37" />
   <line class="horizon" x1="16" y1="68" x2="104" y2="68" />
   <path d="M 24 68 A 36 36 0 0 1 96 68" fill="none" style="stroke: #d97706; stroke-width: 2;" />
+  <circle cx="60" cy="32" r="2.5" style="fill: #b45309;" />
   <circle class="sun-disk" cx="76" cy="40" r="9" style="fill: #f59e0b;" />
 </svg>
```

</details>

<details open>
<summary><b>web/solstice/html/assets/compass.svg</b> <code>(added, +1.1kB: -0 +32)</code></summary>

```diff
@@ -1,0 +1,32 @@
+<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 120" width="120" height="120">
+  <style>
+    /* Azimuth compass rose */
+    .rose-ring {
+      fill: #f8fafc;
+      stroke: #334155;
+      stroke-width: 2;
+    }
+    .cardinal {
+      font-family: ui-monospace, SFMono-Regular, monospace;
+      font-size: 11px;
+      fill: #1e293b;
+      text-anchor: middle;
+    }
+    .needle-north {
+      fill: #dc2626;
+    }
+    .needle-south {
+      fill: #64748b;
+    }
+  </style>
+  <circle class="rose-ring" cx="60" cy="60" r="52" />
+  <line x1="60" y1="22" x2="60" y2="98" style="stroke: #cbd5e1; stroke-width: 1;" />
+  <line x1="22" y1="60" x2="98" y2="60" style="stroke: #cbd5e1; stroke-width: 1;" />
+  <polygon class="needle-north" points="60,26 66,60 54,60" style="fill: #dc2626;" />
+  <polygon class="needle-south" points="60,94 66,60 54,60" style="fill: #64748b;" />
+  <circle cx="60" cy="60" r="4" style="fill: #0f172a;" />
+  <text class="cardinal" x="60" y="19">N</text>
+  <text class="cardinal" x="60" y="109">S</text>
+  <text class="cardinal" x="106" y="64">E</text>
+  <text class="cardinal" x="14" y="64">W</text>
+</svg>
```

</details>
