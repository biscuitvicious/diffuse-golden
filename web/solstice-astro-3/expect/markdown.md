### Diff Summary

**9 files changed**: **-11** deletions, **+140** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `web/solstice/astro/Makefile` | `136B` | -1 | +1 |
| `web/solstice/astro/README.md` | `0.9kB +53B` | -1 | +2 |
| `web/solstice/astro/package.json` | `391B` | -1 | +1 |
| `web/solstice/astro/src/components/SolarDial.vue` | `4.6kB +1.2kB` | -5 | +45 |
| `web/solstice/astro/src/components/StationPanel.svelte` | `3.8kB +0.8kB` | -2 | +28 |
| `web/solstice/astro/src/data/stations.yaml` | `1kB +195B` | -0 | +11 |
| `web/solstice/astro/src/layouts/Layout.astro` | `3kB +0.6kB` | -1 | +22 |
| `web/solstice/astro/src/pages/index.astro` | `1.3kB +98B` | -0 | +1 |
| `web/solstice/astro/src/content/notes.md` | `added, +464B` | -0 | +29 |

<details open>
<summary><b>web/solstice/astro/Makefile</b> <code>(136B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 2
+STAGE = 3
 PYTHON ?= python3
 
 .PHONY: verify clean
 
```

</details>

<details open>
<summary><b>web/solstice/astro/README.md</b> <code>(0.9kB +53B: -1 +2)</code></summary>

```diff
@@ -9,9 +9,10 @@
 - `src/components/SolarDial.vue` — Vue 3 solar elevation dial component.
 - `src/components/StationPanel.svelte` — Svelte station selector panel.
 - `src/data/stations.yaml` — Observatory station catalog.
 - `src/content/almanac.md` — Markdown almanac note with YAML frontmatter.
+- `src/content/notes.md` — Engineering notes with TOML frontmatter and Svelte/Astro code fences.
 - `Makefile` — Verification (`make verify`).
 
 ## Current stage
 
-Stage 2 — interactive Vue directives (`@click`, `:class`, `v-for`, `#caption`), Svelte module script & control blocks (`{#if}`/`{:else if}`, `{@const}`, `{@html}`), theme tokens, and expanded YAML.
+Stage 3 — TOML frontmatter notes, async Svelte blocks (`{#await}`, `{#key}`), Vue keyboard shortcuts/`v-model`/`v-show`, JSON-LD, and print stylesheet.
```

</details>

<details open>
<summary><b>web/solstice/astro/package.json</b> <code>(391B: -1 +1)</code></summary>

```diff
@@ -5,9 +5,9 @@
   "version": "0.1.0",
   "scripts": {
     "dev": "astro dev",
     "build": "astro build",
-    "verify": "python3 ../harness/verify_dial.py --stage 2 --dir ."
+    "verify": "python3 ../harness/verify_dial.py --stage 3 --dir ."
   },
   "dependencies": {
     "astro": "^5.0.0",
     "@astrojs/vue": "^5.0.0",
```

</details>

<details open>
<summary><b>web/solstice/astro/src/components/SolarDial.vue</b> <code>(4.6kB +1.2kB: -5 +45)</code></summary>

```diff
@@ -11,8 +11,10 @@
   dayOfYear: 1,
 });
 
 const mode = ref<"noon" | "solstice">("noon");
+const showTicks = ref<boolean>(true);
+const customLat = ref<string>(String(props.latitude));
 const degreeTicks = [0, 30, 60, 90, 120, 150, 180];
 
 /**
  * Estimate solar declination in degrees for a 1-indexed day of year.

@@ -28,10 +30,15 @@
 );
 
 const declination = computed<number>(() => solarDeclination(effectiveDoy.value));
 
+const activeLat = computed<number>(() => {
+  const parsed = Number(customLat.value);
+  return Number.isFinite(parsed) ? Math.max(-66, Math.min(66, parsed)) : props.latitude;
+});
+
 const noonElevation = computed<number>(() =>
-  Math.max(0, 90 - Math.abs(props.latitude - declination.value)),
+  Math.max(0, 90 - Math.abs(activeLat.value - declination.value)),
 );
 
 const markerStyle = computed(() => {
   const angle = Math.PI * (1 - Math.min(1, noonElevation.value / 90));

@@ -45,16 +52,27 @@
 }
 
 function resetDial() {
   mode.value = "noon";
+  customLat.value = String(props.latitude);
+}
+
+function nudge(delta: number) {
+  const next = Math.max(-66, Math.min(66, activeLat.value + delta));
+  customLat.value = next.toFixed(1);
 }
 </script>
 
 <template>
-  <section class="panel dial-card">
+  <section
+    class="panel dial-card"
+    tabindex="0"
+    @keydown.left="nudge(-1)"
+    @keydown.right="nudge(1)"
+  >
     <div class="dial-head">
       <h2>{{ stationName }} Solar Dial</h2>
-      <div class="modes">
+      <div class="modes no-print">
         <button type="button" :class="{ active: mode === 'noon' }" @click="setMode('noon')">
           Today
         </button>
         <button type="button" :class="{ active: mode === 'solstice' }" @click="setMode('solstice')">

@@ -63,26 +81,39 @@
         <a href="#reset" @click.prevent="resetDial()">Reset</a>
       </div>
     </div>
 
+    <div class="dial-controls no-print">
+      <label>
+        Lat:
+        <input v-model="customLat" type="text" style="width: 5.5rem;" />
+      </label>
+      <button type="button" @click="showTicks = !showTicks">
+        {{ showTicks ? "Hide ticks" : "Show ticks" }}
+      </button>
+    </div>
+
     <p v-if="noonElevation > 0" class="readout">
       Noon elevation: <strong>{{ noonElevation.toFixed(1) }}&deg;</strong>
-      (DOY {{ effectiveDoy }})
+      (DOY {{ effectiveDoy }} &middot; {{ activeLat.toFixed(1) }}&deg;)
     </p>
     <p v-else class="readout">Polar night</p>
 
     <svg viewBox="0 0 180 100" width="100%" height="120" role="img" aria-label="Solar elevation dial">
-      <line x1="12" y1="84" x2="168" y2="84" class="horizon" />
+      <line x1="12" y1="84" x2="168" y2="84" class="horizon" style="stroke: #64748b; stroke-width: 1.5;" />
       <path d="M 24 84 A 66 60 0 0 1 156 84" class="arc" />
-      <line
-        v-for="tick in degreeTicks"
-        :key="tick"
-        class="tick"
-        :x1="90 + 60 * Math.cos((tick * Math.PI) / 180)"
-        :y1="84 - 54 * Math.sin((tick * Math.PI) / 180)"
-        :x2="90 + 68 * Math.cos((tick * Math.PI) / 180)"
-        :y2="84 - 62 * Math.sin((tick * Math.PI) / 180)"
-      />
+      <g v-show="showTicks">
+        <line
+          v-for="tick in degreeTicks"
+          :key="tick"
+          class="tick"
+          style="stroke: #94a3b8; stroke-width: 1.2;"
+          :x1="90 + 60 * Math.cos((tick * Math.PI) / 180)"
+          :y1="84 - 54 * Math.sin((tick * Math.PI) / 180)"
+          :x2="90 + 68 * Math.cos((tick * Math.PI) / 180)"
+          :y2="84 - 62 * Math.sin((tick * Math.PI) / 180)"
+        />
+      </g>
       <circle cx="118" cy="34" r="8" class="sun" :style="markerStyle" />
     </svg>
 
     <slot #caption>

@@ -154,5 +185,14 @@
   margin: 0.35rem 0 0;
   font-size: 0.85rem;
   color: #64748b;
 }
+
+.dial-controls {
+  display: flex;
+  align-items: center;
+  gap: 0.5rem;
+  margin-top: 0.6rem;
+}
 </style>
+
+<style media="print">.no-print { display: none !important; }</style>
```

</details>

<details open>
<summary><b>web/solstice/astro/src/components/StationPanel.svelte</b> <code>(3.8kB +0.8kB: -2 +28)</code></summary>

```diff
@@ -14,13 +14,19 @@
   export let stations: Station[] = [];
   export let selected: string = stations[0]?.id ?? "meridian";
 
   let query = "";
+  let hemisphere: "all" | "north" | "south" = "all";
   let latitude = stations[0]?.lat ?? DEFAULT_LAT;
   let disabled = false;
 
-  $: filtered = stations.filter((st) =>
-    st.name.toLowerCase().includes(query.trim().toLowerCase()),
+  $: filtered = stations.filter((st) => {
+    if (hemisphere !== "all" && st.hemisphere !== hemisphere) return false;
+    return st.name.toLowerCase().includes(query.trim().toLowerCase());
+  });
+
+  $: ephemerisPromise = Promise.resolve(
+    filtered.map((st) => ({ id: st.id, daylight: computeDaylight(st.lat) })),
   );
 
   function select(id: string) {
     const match = stations.find((st) => st.id === id);

@@ -49,14 +55,29 @@
 <section class="panel">
   <h2>Stations</h2>
   <div class="controls">
     <input type="search" placeholder="Filter stations..." bind:value={query} {disabled} />
+    <select bind:value={hemisphere} aria-label="Hemisphere">
+      <option value="all">All hemispheres</option>
+      <option value="north">North</option>
+      <option value="south">South</option>
+    </select>
     <label>
       Lat ({latitude.toFixed(1)}&deg;)
       <input type="range" min="-66" max="66" step="0.5" value={latitude} on:input={handleInput} />
     </label>
   </div>
 
+  {#await ephemerisPromise}
+    <p class="empty">Computing ephemeris&hellip;</p>
+  {:then rows}
+    {#key selected}
+      <p class="empty">{rows.length} station(s) ready &middot; active: {selected}</p>
+    {/key}
+  {:catch err}
+    <p class="empty">Error: {err.message}</p>
+  {/await}
+
   {#if filtered.length > 0}
     <ul class="station-list">
       {#each filtered as st (st.id)}
         {@const daylight = computeDaylight(st.lat)}

@@ -115,8 +136,13 @@
     border-color: #d97706;
     background-color: #fef3c7;
   }
 
+  button:focus-visible {
+    outline: 2px solid #b45309;
+    outline-offset: 2px;
+  }
+
   .meta {
     color: #64748b;
     font-size: 0.9rem;
   }
```

</details>

<details open>
<summary><b>web/solstice/astro/src/data/stations.yaml</b> <code>(1kB +195B: -0 +11)</code></summary>

```diff
@@ -1,5 +1,8 @@
 # Observatory catalog for the Solar Dial Islands demo
+defaults:
+  twilight_deg: -18
+  precision: 2
 stations:
   - id: meridian
     name: Meridian
     lat: 51.48

@@ -31,8 +34,16 @@
     tz: CLT
     elevation_m: 2635
     hemisphere: south
     twilight_deg: -18
+  - id: siding
+    name: Siding Spring
+    lat: -31.27
+    lon: 149.06
+    tz: AEST
+    elevation_m: 1165
+    hemisphere: south
+    twilight_deg: -18
   - id: sutherland
     name: Sutherland
     lat: -32.38
     lon: 20.81
```

</details>

<details open>
<summary><b>web/solstice/astro/src/layouts/Layout.astro</b> <code>(3kB +0.6kB: -1 +22)</code></summary>

```diff
@@ -75,9 +75,30 @@
         border: 1px solid var(--border);
         border-radius: 0.5rem;
         padding: 1.25rem;
       }
+
+      @media print {
+        body {
+          background-color: #ffffff;
+          color: #000000;
+          padding: 0;
+        }
+        .panel {
+          border-color: #94a3b8;
+          break-inside: avoid;
+        }
+      }
     </style>
+    <script type="application/ld+json">
+      {
+        "@context": "https://schema.org",
+        "@type": "WebApplication",
+        "name": "Solar Dial Islands",
+        "applicationCategory": "UtilityApplication",
+        "description": "Astro host composing Vue solar dial and Svelte station panel islands."
+      }
+    </script>
     <script>
       const preferred = window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
       document.documentElement.dataset.theme = preferred;
     </script>

@@ -91,9 +112,9 @@
       <main>
         <slot />
       </main>
       <footer style="margin-top: 1.5rem; font-size: 0.9rem; color: var(--muted);">
-        <p style="margin: 0;">Solar Dial Islands &middot; Stage 2</p>
+        <p style="margin: 0;">Solar Dial Islands &middot; Stage 3</p>
       </footer>
     </div>
   </body>
 </html>
```

</details>

<details open>
<summary><b>web/solstice/astro/src/pages/index.astro</b> <code>(1.3kB +98B: -0 +1)</code></summary>

```diff
@@ -10,8 +10,9 @@
   { id: "meridian", name: "Meridian", lat: 51.48, tz: "UTC", hemisphere: "north" as const },
   { id: "lapalma", name: "La Palma", lat: 28.76, tz: "WET", hemisphere: "north" as const },
   { id: "maunakea", name: "Maunakea", lat: 19.82, tz: "HST", hemisphere: "north" as const },
   { id: "paranal", name: "Paranal", lat: -24.63, tz: "CLT", hemisphere: "south" as const },
+  { id: "siding", name: "Siding Spring", lat: -31.27, tz: "AEST", hemisphere: "south" as const },
   { id: "sutherland", name: "Sutherland", lat: -32.38, tz: "SAST", hemisphere: "south" as const },
 ];
 
 const initial = stations[0];
```

</details>

<details open>
<summary><b>web/solstice/astro/src/content/notes.md</b> <code>(added, +464B: -0 +29)</code></summary>

```diff
@@ -1,0 +1,29 @@
++++
+title = "Solar Dial Engineering Notes"
+stage = 3
+updated = "2027-01-02"
+
+[solar]
+obliquity_deg = 23.44
+civil_twilight = -6
+astronomical_twilight = -18
++++
+
+# Engineering Notes
+
+Notes covering cross-framework props between Astro, Vue, and Svelte islands.
+
+```svelte
+{#await ephemerisPromise}
+  <p>Loading ephemeris...</p>
+{:then data}
+  <p>{data.length} stations ready</p>
+{/await}
+```
+
+```astro
+---
+const title = "Solar Dial";
+---
+<Layout title={title} />
+```
```

</details>
