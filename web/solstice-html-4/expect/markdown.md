### Diff Summary

**6 files changed**: **-11** deletions, **+137** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `web/solstice/html/Makefile` | `201B` | -1 | +1 |
| `web/solstice/html/README.md` | `0.9kB −24B` | -1 | +1 |
| `web/solstice/html/index.html` | `21kB +4.4kB` | -9 | +132 |
| `web/solstice/html/assets/compass.svg` | `1.3kB +96B` | -0 | +1 |
| `web/solstice/html/assets/dial.svg` | `1.3kB +102B` | -0 | +1 |
| `web/solstice/html/assets/twilight-band.svg` | `1.7kB +107B` | -0 | +1 |

<details open>
<summary><b>web/solstice/html/Makefile</b> <code>(201B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 3
+STAGE = 4
 PYTHON ?= python3
 PORT ?= 8081
 
 .PHONY: verify serve clean
```

</details>

<details open>
<summary><b>web/solstice/html/README.md</b> <code>(0.9kB −24B: -1 +1)</code></summary>

```diff
@@ -11,5 +11,5 @@
 - `Makefile` — Verification (`make verify`) and local preview (`make serve`).
 
 ## Current stage
 
-Stage 3 — theme switcher (`light`/`dark`/`dusk`), OKLCH probe, JSON-LD, importmap, ES module, plain-text script, and twilight band SVG.
+Stage 4 — live filterable 6-station catalog, JSON/CSV export preview, focus row highlighting, and print styles.
```

</details>

<details open>
<summary><b>web/solstice/html/index.html</b> <code>(21kB +4.4kB: -9 +132)</code></summary>

```diff
@@ -191,10 +191,43 @@
       body {
         padding: 1rem 0.75rem;
       }
     }
+
+    @media print {
+      body {
+        background-color: #ffffff;
+        color: #000000;
+        padding: 0;
+      }
+      .card {
+        border: 1px solid #94a3b8;
+        break-inside: avoid;
+      }
+      tr.is-focused {
+        background-color: transparent;
+      }
+    }
+
+    tr.is-focused {
+      background-color: #fef3c7;
+      color: #0f172a;
+    }
+
+    .export-box {
+      display: block;
+      margin-top: 0.75rem;
+      padding: 0.6rem 0.75rem;
+      border: 1px solid var(--border);
+      border-radius: 0.35rem;
+      font-family: ui-monospace, SFMono-Regular, monospace;
+      font-size: 0.8rem;
+      white-space: pre-wrap;
+      color: var(--muted-ink);
+    }
   </style>
   <style>.sr-only { position: absolute; width: 1px; height: 1px; overflow: hidden; }</style>
+  <style media="print">.no-print { display: none !important; }</style>
 
   <script type="application/ld+json">
     {
       "@context": "https://schema.org",

@@ -238,9 +271,9 @@
       </div>
     </header>
 
     <main>
-      <section class="card" aria-labelledby="controls-title">
+      <section class="card no-print" aria-labelledby="controls-title">
         <h2 id="controls-title" style="margin: 0 0 0.75rem; font-size: 1.2rem;">Observer Controls</h2>
         <form class="controls" onsubmit="return applyCustomCoordinate(event)">
           <label>
             Station

@@ -287,29 +320,50 @@
         <img src="assets/twilight-band.svg" alt="Solar twilight phase band diagram" style="width: 100%; height: auto; display: block; border-radius: 0.35rem;">
       </section>
 
       <section class="card" aria-labelledby="stations-title">
-        <h2 id="stations-title" style="margin: 0 0 0.75rem; font-size: 1.2rem;">Observatory Stations</h2>
+        <div style="display: flex; flex-wrap: wrap; justify-content: space-between; align-items: end; gap: 0.75rem; margin-bottom: 0.75rem;">
+          <h2 id="stations-title" style="margin: 0; font-size: 1.2rem;">Observatory Stations</h2>
+          <div class="controls no-print">
+            <label>
+              Filter
+              <input id="station-filter" type="search" placeholder="Search name&hellip;" oninput="filterStations(this.value)" onfocus="this.select()" style="width: 11rem;">
+            </label>
+            <label>
+              Hemisphere
+              <select id="hemisphere-filter" onchange="filterHemisphere(this.value)">
+                <option value="all">All</option>
+                <option value="north">North</option>
+                <option value="south">South</option>
+              </select>
+            </label>
+            <button type="button" onclick="exportCatalog('json')">JSON</button>
+            <button type="button" onclick="exportCatalog('csv')">CSV</button>
+            <button type="button" onclick="copySummary(this)">Copy Summary</button>
+          </div>
+        </div>
         <table>
           <thead>
             <tr>
               <th scope="col">Station</th>
               <th scope="col">Latitude</th>
+              <th scope="col">Zone</th>
               <th scope="col">Noon Elevation</th>
               <th scope="col">Daylight (h)</th>
             </tr>
           </thead>
           <tbody id="station-rows"></tbody>
         </table>
+        <output id="export-preview" class="export-box" aria-live="polite">Select JSON or CSV to preview the filtered station catalog.</output>
       </section>
     </main>
 
     <footer style="margin-top: 1.5rem; font-size: 0.9rem; color: var(--muted-ink);">
-      <p style="margin: 0;">Offline solar reference &middot; Solstice Stage 3</p>
+      <p style="margin: 0;">Offline solar reference &middot; Solstice Stage 4</p>
     </footer>
   </div>
 
-  <script>window.SOLSTICE_BUILD = "stage-3";</script>
+  <script>window.SOLSTICE_BUILD = "stage-4";</script>
 
   <script type="text/plain" id="ephemeris-note">
     Note: Declination uses the sinusoidal approximation 23.44 * sin(2*pi/365 * (doy - 81)).
     Civil twilight ends at -6 deg, nautical at -12 deg, astronomical at -18 deg.

@@ -318,8 +372,11 @@
   <script type="application/json" id="station-catalog">
     [
       { "id": "meridian", "name": "Meridian", "lat": 51.48, "tz": "UTC" },
       { "id": "lapalma", "name": "La Palma", "lat": 28.76, "tz": "WET" },
+      { "id": "maunakea", "name": "Maunakea", "lat": 19.82, "tz": "HST" },
+      { "id": "paranal", "name": "Paranal", "lat": -24.63, "tz": "CLT" },
+      { "id": "siding", "name": "Siding Spring", "lat": -31.27, "tz": "AEST" },
       { "id": "sutherland", "name": "Sutherland", "lat": -32.38, "tz": "SAST" }
     ]
   </script>
 

@@ -330,8 +387,10 @@
 
     let activeLat = stations[0].lat;
     let activeLabel = stations[0].name;
     let activeDate = new Date();
+    let searchQuery = "";
+    let hemisphere = "all";
 
     function setTheme(name) {
       document.documentElement.setAttribute("data-theme", name);
     }

@@ -458,21 +517,85 @@
       document.getElementById("station-select").value = stations[0].id;
       document.getElementById("coord-status").textContent = "Reset to today.";
     }
 
+    function visibleStations() {
+      const q = searchQuery.trim().toLowerCase();
+      return stations.filter((st) => {
+        if (hemisphere === "north" && st.lat < 0) return false;
+        if (hemisphere === "south" && st.lat >= 0) return false;
+        return !q || st.name.toLowerCase().includes(q) || st.tz.toLowerCase().includes(q);
+      });
+    }
+
+    function filterStations(query) {
+      searchQuery = query;
+      render();
+    }
+
+    function filterHemisphere(choice) {
+      hemisphere = choice;
+      render();
+    }
+
+    function highlightStationRow(btn) {
+      document.querySelectorAll("#station-rows tr").forEach((row) => row.classList.remove("is-focused"));
+      const row = btn.closest("tr");
+      if (row) row.classList.add("is-focused");
+    }
+
+    /**
+     * Export the currently filtered station catalog to JSON or CSV preview.
+     * @param {"json" | "csv"} format
+     * @returns {string}
+     */
+    function exportCatalog(format) {
+      const doy = dayOfYear(activeDate);
+      const list = visibleStations().map((st) => ({
+        id: st.id,
+        name: st.name,
+        lat: st.lat,
+        tz: st.tz,
+        noonDeg: Number(noonElevation(st.lat, doy).toFixed(1)),
+        daylightHours: Number(daylightHours(st.lat, doy).toFixed(2)),
+      }));
+      const out =
+        format === "csv"
+          ? [
+              "id,name,lat,tz,noonDeg,daylightHours",
+              ...list.map((r) => [r.id, r.name, r.lat, r.tz, r.noonDeg, r.daylightHours].join(",")),
+            ].join("\n")
+          : JSON.stringify(list, null, 2);
+      document.getElementById("export-preview").textContent = out;
+      return out;
+    }
+
+    function copySummary(btn) {
+      const text = document.getElementById("summary").textContent;
+      if (navigator.clipboard && navigator.clipboard.writeText) {
+        navigator.clipboard.writeText(text).catch(() => {});
+      }
+      btn.textContent = "Copied";
+      setTimeout(() => {
+        btn.textContent = "Copy Summary";
+      }, 1500);
+    }
+
     function render() {
       const doy = dayOfYear(activeDate);
       const rows = document.getElementById("station-rows");
       rows.innerHTML = "";
-      stations.forEach((st) => {
+      visibleStations().forEach((st) => {
         const hrs = daylightHours(st.lat, doy);
         const elev = noonElevation(st.lat, doy);
         const tr = document.createElement("tr");
+        const safeId = st.id.replace(/[^a-z0-9_-]/gi, "");
         tr.innerHTML =
-          "<td>" + st.name + "</td>" +
-          "<td>" + st.lat.toFixed(2) + "&deg;</td>" +
-          "<td>" + elev.toFixed(1) + "&deg;</td>" +
-          "<td>" + hrs.toFixed(2) + " h</td>";
+          `<td><button type="button" onfocus="highlightStationRow(this)" onclick="selectStation('${safeId}')" style="border: none; background: transparent; padding: 0; text-decoration: underline;">${st.name}</button></td>` +
+          `<td>${st.lat.toFixed(2)}&deg;</td>` +
+          `<td>${st.tz}</td>` +
+          `<td>${elev.toFixed(1)}&deg;</td>` +
+          `<td>${hrs.toFixed(2)} h</td>`;
         rows.appendChild(tr);
       });
       const hrs = daylightHours(activeLat, doy);
       const elev = noonElevation(activeLat, doy);
```

</details>

<details open>
<summary><b>web/solstice/html/assets/compass.svg</b> <code>(1.3kB +96B: -0 +1)</code></summary>

```diff
@@ -1,5 +1,6 @@
 <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 120" width="120" height="120">
+  <desc>Theme-adaptive azimuth compass rose with north-south needle and cardinal labels.</desc>
   <style>
     /* Azimuth compass rose (theme-adaptive) */
     :root {
       color: #334155;
```

</details>

<details open>
<summary><b>web/solstice/html/assets/dial.svg</b> <code>(1.3kB +102B: -0 +1)</code></summary>

```diff
@@ -1,5 +1,6 @@
 <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 120 120" width="120" height="120">
+  <desc>Theme-adaptive solar elevation dial showing horizon line, sun path, and zenith marker.</desc>
   <style>
     /* Solar elevation dial (theme-adaptive) */
     :root {
       color: #334155;
```

</details>

<details open>
<summary><b>web/solstice/html/assets/twilight-band.svg</b> <code>(1.7kB +107B: -0 +1)</code></summary>

```diff
@@ -1,5 +1,6 @@
 <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 640 72" width="640" height="72">
+  <desc>Gradient band illustrating night, astronomical twilight (-18 degrees), and daylight phases.</desc>
   <style>
     /* Twilight phase bands */
     .label {
       font-family: ui-monospace, SFMono-Regular, monospace;
```

</details>
