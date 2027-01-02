### Diff Summary

**9 files changed**: **-25** deletions, **+255** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `web/solstice/astro/Makefile` | `136B` | -1 | +1 |
| `web/solstice/astro/README.md` | `0.9kB +100B` | -1 | +1 |
| `web/solstice/astro/package.json` | `391B` | -1 | +1 |
| `web/solstice/astro/src/components/SolarDial.vue` | `3.5kB +1.9kB` | -9 | +94 |
| `web/solstice/astro/src/components/StationPanel.svelte` | `2.9kB +1.8kB` | -5 | +74 |
| `web/solstice/astro/src/content/almanac.md` | `0.6kB +181B` | -1 | +13 |
| `web/solstice/astro/src/data/stations.yaml` | `0.8kB +422B` | -0 | +22 |
| `web/solstice/astro/src/layouts/Layout.astro` | `2.4kB +0.9kB` | -3 | +40 |
| `web/solstice/astro/src/pages/index.astro` | `1.2kB +358B` | -4 | +9 |

<details open>
<summary><b>web/solstice/astro/Makefile</b> <code>(136B: -1 +1)</code></summary>

```diff
@@ -1,5 +1,5 @@
-STAGE = 1
+STAGE = 2
 PYTHON ?= python3
 
 .PHONY: verify clean
 
```

</details>

<details open>
<summary><b>web/solstice/astro/README.md</b> <code>(0.9kB +100B: -1 +1)</code></summary>

```diff
@@ -13,5 +13,5 @@
 - `Makefile` — Verification (`make verify`).
 
 ## Current stage
 
-Stage 1 — Astro islands baseline with Vue solar dial, Svelte station panel, and YAML frontmatter.
+Stage 2 — interactive Vue directives (`@click`, `:class`, `v-for`, `#caption`), Svelte module script & control blocks (`{#if}`/`{:else if}`, `{@const}`, `{@html}`), theme tokens, and expanded YAML.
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
-    "verify": "python3 ../harness/verify_dial.py --stage 1 --dir ."
+    "verify": "python3 ../harness/verify_dial.py --stage 2 --dir ."
   },
   "dependencies": {
     "astro": "^5.0.0",
     "@astrojs/vue": "^5.0.0",
```

</details>

<details open>
<summary><b>web/solstice/astro/src/components/SolarDial.vue</b> <code>(3.5kB +1.9kB: -9 +94)</code></summary>

```diff
@@ -1,6 +1,6 @@
 <script setup lang="ts">
-import { computed } from "vue";
+import { computed, ref } from "vue";
 
 interface Props {
   stationName: string;
   latitude: number;

@@ -10,12 +10,26 @@
 const props = withDefaults(defineProps<Props>(), {
   dayOfYear: 1,
 });
 
-const declination = computed<number>(() =>
-  23.44 * Math.sin(((2 * Math.PI) / 365) * (props.dayOfYear - 81)),
+const mode = ref<"noon" | "solstice">("noon");
+const degreeTicks = [0, 30, 60, 90, 120, 150, 180];
+
+/**
+ * Estimate solar declination in degrees for a 1-indexed day of year.
+ * @param doy Day of year (1..365)
+ * @returns Declination angle in degrees
+ */
+function solarDeclination(doy: number): number {
+  return 23.44 * Math.sin(((2 * Math.PI) / 365) * (doy - 81));
+}
+
+const effectiveDoy = computed<number>(() =>
+  mode.value === "solstice" ? 172 : props.dayOfYear,
 );
 
+const declination = computed<number>(() => solarDeclination(effectiveDoy.value));
+
 const noonElevation = computed<number>(() =>
   Math.max(0, 90 - Math.abs(props.latitude - declination.value)),
 );
 

@@ -24,33 +38,93 @@
   return {
     transform: `rotate(${(angle * 180) / Math.PI}deg)`,
   };
 });
+
+function setMode(next: "noon" | "solstice") {
+  mode.value = next;
+}
+
+function resetDial() {
+  mode.value = "noon";
+}
 </script>
 
 <template>
   <section class="panel dial-card">
-    <h2>{{ stationName }} Solar Dial</h2>
+    <div class="dial-head">
+      <h2>{{ stationName }} Solar Dial</h2>
+      <div class="modes">
+        <button type="button" :class="{ active: mode === 'noon' }" @click="setMode('noon')">
+          Today
+        </button>
+        <button type="button" :class="{ active: mode === 'solstice' }" @click="setMode('solstice')">
+          Solstice
+        </button>
+        <a href="#reset" @click.prevent="resetDial()">Reset</a>
+      </div>
+    </div>
+
     <p v-if="noonElevation > 0" class="readout">
       Noon elevation: <strong>{{ noonElevation.toFixed(1) }}&deg;</strong>
+      (DOY {{ effectiveDoy }})
     </p>
     <p v-else class="readout">Polar night</p>
+
     <svg viewBox="0 0 180 100" width="100%" height="120" role="img" aria-label="Solar elevation dial">
       <line x1="12" y1="84" x2="168" y2="84" class="horizon" />
       <path d="M 24 84 A 66 60 0 0 1 156 84" class="arc" />
+      <line
+        v-for="tick in degreeTicks"
+        :key="tick"
+        class="tick"
+        :x1="90 + 60 * Math.cos((tick * Math.PI) / 180)"
+        :y1="84 - 54 * Math.sin((tick * Math.PI) / 180)"
+        :x2="90 + 68 * Math.cos((tick * Math.PI) / 180)"
+        :y2="84 - 62 * Math.sin((tick * Math.PI) / 180)"
+      />
       <circle cx="118" cy="34" r="8" class="sun" :style="markerStyle" />
     </svg>
+
+    <slot #caption>
+      <p class="caption">Mode: {{ mode }}</p>
+    </slot>
   </section>
 </template>
 
-<style scoped>
+<style scoped lang="scss">
+:root {
+  --dial-gold: #f59e0b;
+  --dial-amber: #b45309;
+}
+
+.dial-head {
+  display: flex;
+  justify-content: space-between;
+  align-items: center;
+  gap: 0.5rem;
+  flex-wrap: wrap;
+}
+
 .dial-card h2 {
-  margin: 0 0 0.5rem;
+  margin: 0;
   font-size: 1.2rem;
 }
 
+.modes {
+  display: flex;
+  align-items: center;
+  gap: 0.4rem;
+}
+
+.modes button.active {
+  background-color: var(--dial-gold);
+  color: #0f172a;
+  border-color: var(--dial-amber);
+}
+
 .readout {
-  margin: 0 0 0.75rem;
+  margin: 0.5rem 0 0.75rem;
   color: #475569;
 }
 
 .horizon {

@@ -58,16 +132,27 @@
   stroke-width: 1.5;
   stroke-dasharray: 4 3;
 }
 
+.tick {
+  stroke: #94a3b8;
+  stroke-width: 1.2;
+}
+
 .arc {
   fill: none;
-  stroke: #f59e0b;
+  stroke: var(--dial-gold);
   stroke-width: 3;
 }
 
 .sun {
-  fill: #f59e0b;
-  stroke: #b45309;
+  fill: var(--dial-gold);
+  stroke: var(--dial-amber);
   stroke-width: 1.5;
 }
+
+.caption {
+  margin: 0.35rem 0 0;
+  font-size: 0.85rem;
+  color: #64748b;
+}
 </style>
```

</details>

<details open>
<summary><b>web/solstice/astro/src/components/StationPanel.svelte</b> <code>(2.9kB +1.8kB: -5 +74)</code></summary>

```diff
@@ -1,40 +1,98 @@
+<script context="module" lang="ts">
+  export const DEFAULT_LAT = 51.48;
+</script>
+
 <script lang="ts">
   export interface Station {
     id: string;
     name: string;
     lat: number;
     tz: string;
+    hemisphere?: "north" | "south";
   }
 
   export let stations: Station[] = [];
   export let selected: string = stations[0]?.id ?? "meridian";
 
+  let query = "";
+  let latitude = stations[0]?.lat ?? DEFAULT_LAT;
+  let disabled = false;
+
+  $: filtered = stations.filter((st) =>
+    st.name.toLowerCase().includes(query.trim().toLowerCase()),
+  );
+
   function select(id: string) {
-    selected = id;
+    const match = stations.find((st) => st.id === id);
+    if (!match) return;
+    selected = match.id;
+    latitude = match.lat;
+  }
+
+  function handleInput(event: Event) {
+    const target = event.currentTarget as HTMLInputElement;
+    latitude = Number(target.value);
+  }
+
+  function computeDaylight(latDeg: number): string {
+    const rad = (latDeg * Math.PI) / 180;
+    const decl = (23.44 * Math.sin(((2 * Math.PI) / 365) * -80) * Math.PI) / 180;
+    const cosH = Math.max(-1, Math.min(1, -Math.tan(rad) * Math.tan(decl)));
+    return ((2 * Math.acos(cosH) * 12) / Math.PI).toFixed(1);
+  }
+
+  function formatTzBadge(tz: string): string {
+    return `<code>${tz}</code>`;
   }
 </script>
 
 <section class="panel">
   <h2>Stations</h2>
-  <ul class="station-list">
-    {#each stations as st (st.id)}
-      <li>
-        <button type="button" on:click={() => select(st.id)}>
-          <span>{st.name}</span>
-          <span class="meta">{st.lat.toFixed(2)}&deg; &middot; {st.tz}</span>
-        </button>
-      </li>
-    {/each}
-  </ul>
+  <div class="controls">
+    <input type="search" placeholder="Filter stations..." bind:value={query} {disabled} />
+    <label>
+      Lat ({latitude.toFixed(1)}&deg;)
+      <input type="range" min="-66" max="66" step="0.5" value={latitude} on:input={handleInput} />
+    </label>
+  </div>
+
+  {#if filtered.length > 0}
+    <ul class="station-list">
+      {#each filtered as st (st.id)}
+        {@const daylight = computeDaylight(st.lat)}
+        <li>
+          <button
+            type="button"
+            class:active={st.id === selected}
+            on:click={() => select(st.id)}
+          >
+            <span>{st.name}</span>
+            <span class="meta">{daylight}h &middot; {@html formatTzBadge(st.tz)}</span>
+          </button>
+        </li>
+      {/each}
+    </ul>
+  {:else if query.length > 0}
+    <p class="empty">No stations match "{query}".</p>
+  {:else}
+    <p class="empty">No stations loaded.</p>
+  {/if}
 </section>
 
-<style>
+<style lang="scss">
   h2 {
     margin: 0 0 0.75rem;
     font-size: 1.2rem;
   }
 
+  .controls {
+    display: flex;
+    flex-direction: column;
+    gap: 0.5rem;
+    margin-bottom: 0.75rem;
+  }
+
   .station-list {
     list-style: none;
     margin: 0;
     padding: 0;

@@ -52,9 +110,20 @@
     background-color: #ffffff;
     cursor: pointer;
   }
 
+  button.active {
+    border-color: #d97706;
+    background-color: #fef3c7;
+  }
+
   .meta {
     color: #64748b;
     font-size: 0.9rem;
   }
+
+  .empty {
+    margin: 0.5rem 0 0;
+    color: #64748b;
+    font-style: italic;
+  }
 </style>
```

</details>

<details open>
<summary><b>web/solstice/astro/src/content/almanac.md</b> <code>(0.6kB +181B: -1 +13)</code></summary>

```diff
@@ -1,13 +1,19 @@
 ---
 title: Solar Dial Almanac
 updated: 2027-01-02
 author: Meridian Editorial
+revision: 2
 draft: false
+observatory:
+  name: Meridian
+  hemisphere: north
+  latitude: 51.48
 tags:
   - solar
   - astro
-  - islands
+  - vue
+  - svelte
 ---
 
 # Solar Dial Almanac
 

@@ -18,4 +24,10 @@
 export function solarDeclination(dayOfYear: number): number {
   return 23.44 * Math.sin(((2 * Math.PI) / 365) * (dayOfYear - 81));
 }
 ```
+
+```vue
+<template>
+  <SolarDial :latitude="51.48" @click="setMode('noon')" />
+</template>
+```
```

</details>

<details open>
<summary><b>web/solstice/astro/src/data/stations.yaml</b> <code>(0.8kB +422B: -0 +22)</code></summary>

```diff
@@ -5,16 +5,38 @@
     lat: 51.48
     lon: 0.00
     tz: UTC
     elevation_m: 46
+    hemisphere: north
+    twilight_deg: -18
   - id: lapalma
     name: La Palma
     lat: 28.76
     lon: -17.89
     tz: WET
     elevation_m: 2396
+    hemisphere: north
+    twilight_deg: -18
+  - id: maunakea
+    name: Maunakea
+    lat: 19.82
+    lon: -155.47
+    tz: HST
+    elevation_m: 4205
+    hemisphere: north
+    twilight_deg: -18
+  - id: paranal
+    name: Paranal
+    lat: -24.63
+    lon: -70.40
+    tz: CLT
+    elevation_m: 2635
+    hemisphere: south
+    twilight_deg: -18
   - id: sutherland
     name: Sutherland
     lat: -32.38
     lon: 20.81
     tz: SAST
     elevation_m: 1798
+    hemisphere: south
+    twilight_deg: -18
```

</details>

<details open>
<summary><b>web/solstice/astro/src/layouts/Layout.astro</b> <code>(2.4kB +0.9kB: -3 +40)</code></summary>

```diff
@@ -1,15 +1,24 @@
 ---
+/*
+ * Root Astro layout for Solar Dial Islands.
+ * Provides semantic landmarks and theme tokens across Vue and Svelte islands.
+ */
 export interface Props {
   title: string;
   subtitle?: string;
+  theme?: "light" | "dark" | "dusk";
 }
 
-const { title, subtitle = "Multi-framework solar clock dial" } = Astro.props;
+const {
+  title,
+  subtitle = "Multi-framework solar clock dial",
+  theme = "light",
+} = Astro.props;
 ---
 
 <!DOCTYPE html>
-<html lang="en">
+<html lang="en" data-theme={theme}>
   <head>
     <meta charset="utf-8" />
     <meta name="viewport" content="width=device-width, initial-scale=1" />
     <title>{title}</title>

@@ -22,8 +31,32 @@
         --border: #cbd5e1;
         --accent: #f59e0b;
       }
 
+      [data-theme="dark"] {
+        --canvas: #0f172a;
+        --surface: #1e293b;
+        --ink: #f1f5f9;
+        --muted: #94a3b8;
+        --border: #334155;
+        --accent: #fbbf24;
+      }
+
+      [data-theme="dusk"] {
+        --canvas: #1f1635;
+        --surface: #2d1f4e;
+        --ink: #fef3c7;
+        --muted: #d6bcfa;
+        --border: #4c3575;
+        --accent: #fb923c;
+      }
+
+      @supports (color: oklch(0% 0 0)) {
+        [data-theme="dusk"] {
+          --accent: oklch(76% 0.16 55);
+        }
+      }
+
       body {
         margin: 0;
         padding: 2rem 1.25rem;
         font-family: Georgia, "Times New Roman", serif;

@@ -43,8 +76,12 @@
         border-radius: 0.5rem;
         padding: 1.25rem;
       }
     </style>
+    <script>
+      const preferred = window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
+      document.documentElement.dataset.theme = preferred;
+    </script>
   </head>
   <body>
     <div class="shell">
       <header style="border-bottom: 1px solid var(--border); padding-bottom: 1rem; margin-bottom: 1.5rem;">

@@ -54,9 +91,9 @@
       <main>
         <slot />
       </main>
       <footer style="margin-top: 1.5rem; font-size: 0.9rem; color: var(--muted);">
-        <p style="margin: 0;">Solar Dial Islands &middot; Stage 1</p>
+        <p style="margin: 0;">Solar Dial Islands &middot; Stage 2</p>
       </footer>
     </div>
   </body>
 </html>
```

</details>

<details open>
<summary><b>web/solstice/astro/src/pages/index.astro</b> <code>(1.2kB +358B: -4 +9)</code></summary>

```diff
@@ -1,20 +1,25 @@
 ---
+/*
+ * Landing page composing Vue and Svelte interactive islands.
+ */
 import Layout from "../layouts/Layout.astro";
 import SolarDial from "../components/SolarDial.vue";
 import StationPanel from "../components/StationPanel.svelte";
 
 const stations = [
-  { id: "meridian", name: "Meridian", lat: 51.48, tz: "UTC" },
-  { id: "lapalma", name: "La Palma", lat: 28.76, tz: "WET" },
-  { id: "sutherland", name: "Sutherland", lat: -32.38, tz: "SAST" },
+  { id: "meridian", name: "Meridian", lat: 51.48, tz: "UTC", hemisphere: "north" as const },
+  { id: "lapalma", name: "La Palma", lat: 28.76, tz: "WET", hemisphere: "north" as const },
+  { id: "maunakea", name: "Maunakea", lat: 19.82, tz: "HST", hemisphere: "north" as const },
+  { id: "paranal", name: "Paranal", lat: -24.63, tz: "CLT", hemisphere: "south" as const },
+  { id: "sutherland", name: "Sutherland", lat: -32.38, tz: "SAST", hemisphere: "south" as const },
 ];
 
 const initial = stations[0];
 const todayDoy = 2;
 ---
 
-<Layout title="Solar Dial Islands" subtitle="Astro host with Vue dial and Svelte station panel">
+<Layout title="Solar Dial Islands" subtitle="Astro host with Vue dial and Svelte station panel" theme="light">
   <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(16rem, 1fr)); gap: 1rem;">
     <SolarDial client:load stationName={initial.name} latitude={initial.lat} dayOfYear={todayDoy} />
     <StationPanel client:load stations={stations} selected={initial.id} />
   </div>
```

</details>
