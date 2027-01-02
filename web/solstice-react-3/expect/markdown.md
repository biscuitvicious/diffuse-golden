### Diff Summary

**8 files changed**: **-26** deletions, **+195** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `web/solstice/harness/verify_react.py` | `8kB +1.1kB` | -0 | +28 |
| `web/solstice/react/Makefile` | `137B` | -1 | +1 |
| `web/solstice/react/README.md` | `1kB +83B` | -6 | +6 |
| `web/solstice/react/src/App.tsx` | `4.7kB +2.1kB` | -5 | +67 |
| `web/solstice/react/src/components/DataTable.tsx` | `2.1kB +0.6kB` | -1 | +26 |
| `web/solstice/react/src/components/SolarDial.tsx` | `3.1kB +0.9kB` | -9 | +38 |
| `web/solstice/react/src/components/StatusBadge.jsx` | `1.1kB +153B` | -4 | +12 |
| `web/solstice/react/src/types.ts` | `2.7kB +0.7kB` | -0 | +17 |

<details open>
<summary><b>web/solstice/harness/verify_react.py</b> <code>(8kB +1.1kB: -0 +28)</code></summary>

```diff
@@ -25,6 +25,34 @@
             end = text.find("*/", i + 2)
             i = n if end == -1 else end + 2
             continue
+        if ch == "/" and i + 1 < n and text[i + 1] not in {"/", "*"}:
+            # Skip simple single-line regex literals (e.g. /["\n,]/g) when preceded by regex context.
+            prev_idx = i - 1
+            while prev_idx >= 0 and text[prev_idx].isspace():
+                prev_idx -= 1
+            if prev_idx < 0 or text[prev_idx] in "(=,[{;:?&|!>":
+                j = i + 1
+                in_class = False
+                while j < n and text[j] != "\n":
+                    rc = text[j]
+                    if rc == "\\":
+                        j += 2
+                        continue
+                    if rc == "[":
+                        in_class = True
+                    elif rc == "]":
+                        in_class = False
+                    elif rc == "/" and not in_class:
+                        j += 1
+                        while j < n and text[j].isalpha():
+                            j += 1
+                        i = j
+                        break
+                    j += 1
+                else:
+                    out.append(ch)
+                    i += 1
+                continue
         if ch in {'"', "'", "`"}:
             quote = ch
             i += 1
```

</details>

<details open>
<summary><b>web/solstice/react/Makefile</b> <code>(137B: -1 +1)</code></summary>

```diff
@@ -1,4 +1,4 @@
-STAGE = 2
+STAGE = 3
 PYTHON ?= python3
 
 .PHONY: verify clean
```

</details>

<details open>
<summary><b>web/solstice/react/README.md</b> <code>(1kB +83B: -6 +6)</code></summary>

```diff
@@ -5,13 +5,13 @@
 ## Files
 
 - `package.json`, `tsconfig.json` — React 19 and strict TypeScript JSX configuration.
-- `src/types.ts` — Observatory station catalog, twilight phase helper, and telemetry formatting.
-- `src/components/SolarDial.tsx` — SVG solar elevation dial and compound `SolarDial.Legend`.
-- `src/components/DataTable.tsx` — Generic `DataTable<T extends { id: string }>` component.
-- `src/components/StatusBadge.jsx` — Plain JSX status badge and `StatusBadge.Group`.
-- `src/App.tsx` — Root application shell with station filter and fragment layout.
+- `src/types.ts` — Observatory station catalog, theme palettes, twilight helper, and CSV export.
+- `src/components/SolarDial.tsx` — Theme-aware SVG solar dial with zenith ticks and `SolarDial.Legend`.
+- `src/components/DataTable.tsx` — Sortable generic `DataTable<T extends { id: string }>` with empty state.
+- `src/components/StatusBadge.jsx` — Plain JSX status badge with compact mode, `aria-live`, and `StatusBadge.Group`.
+- `src/App.tsx` — Root shell with theme switcher, keyboard shortcuts, export controls, and print footer.
 - `Makefile` — Verification (`make verify`).
 
 ## Current stage
 
-Stage 2 — interactive station filter, generic `DataTable`, fragments, and compound components.
+Stage 3 — theme switcher, keyboard shortcuts, sortable table, telemetry export, and print view.
```

</details>

<details open>
<summary><b>web/solstice/react/src/App.tsx</b> <code>(4.7kB +2.1kB: -5 +67)</code></summary>

```diff
@@ -1,30 +1,51 @@
-import { useState } from "react";
+import { useEffect, useRef, useState } from "react";
 import { DataTable, pickField } from "./components/DataTable";
 import { SolarDial } from "./components/SolarDial";
 import { StatusBadge } from "./components/StatusBadge";
 import {
   STATIONS,
   computeElevation,
+  exportStationsCsv,
   formatCoord,
   formatTelemetry,
   twilightPhase,
 } from "./types";
-import type { Station } from "./types";
+import type { Station, ThemeMode } from "./types";
+
+const THEME_MODES: ThemeMode[] = ["day", "dusk", "night"];
 
 export function App() {
   const [selectedId, setSelectedId] = useState<string>("meridian");
   const [query, setQuery] = useState<string>("");
+  const [theme, setTheme] = useState<ThemeMode>("day");
+  const [sortKey, setSortKey] = useState<keyof Station>("name");
+  const [exportPreview, setExportPreview] = useState<string>("");
+  const filterRef = useRef<HTMLInputElement | null>(null);
+
+  useEffect(() => {
+    const onKeyDown = (event: KeyboardEvent) => {
+      if (event.key === "/") {
+        event.preventDefault();
+        filterRef.current?.focus();
+      } else if (event.key === "Escape") {
+        setQuery("");
+        setExportPreview("");
+      }
+    };
+    window.addEventListener("keydown", onKeyDown);
+    return () => window.removeEventListener("keydown", onKeyDown);
+  }, []);
 
   const filtered = STATIONS.filter((item) =>
     item.name.toLowerCase().includes(query.trim().toLowerCase()),
-  );
+  ).sort((a, b) => String(a[sortKey]).localeCompare(String(b[sortKey])));
   const active = STATIONS.find((item) => item.id === selectedId) ?? STATIONS[0];
   const reading = computeElevation(active, 12);
   const phase = twilightPhase(reading.elevation);
 
   return (
     <>
-      <main className="solstice-app">
+      <main className={`solstice-app mode-${theme}`}>
         <header className="solstice-header">
           <h1>Solstice Solar Clock</h1>
           <StatusBadge.Group label="Solar phase badges">

@@ -34,12 +55,30 @@
               variant={reading.daylight ? "day" : phase === "night" ? "night" : "twilight"}
               data-station={active.id}
             />
+            <StatusBadge
+              label={theme}
+              variant={theme}
+              compact
+            />
           </StatusBadge.Group>
+          <div className="theme-switcher" role="group" aria-label="Theme mode">
+            {THEME_MODES.map((mode) => (
+              <button
+                key={mode}
+                type="button"
+                aria-pressed={theme === mode}
+                onClick={() => setTheme(mode)}
+              >
+                {mode}
+              </button>
+            ))}
+          </div>
         </header>
         <section className="dial-panel">
           <SolarDial
             station={active}
             reading={reading}
+            theme={theme}
             onSelect={setSelectedId}
           />
           {active && <SolarDial.Legend station={active} reading={reading} />}

@@ -49,15 +88,32 @@
           <label className="filter-field">
             Filter stations
             <input
+              ref={filterRef}
               type="search"
               value={query}
-              placeholder="Search observatories..."
+              placeholder="Search observatories (press /)..."
               onChange={(event) => setQuery(event.target.value)}
             />
           </label>
+          <div className="export-controls">
+            <button
+              type="button"
+              onClick={() => setExportPreview(exportStationsCsv(filtered))}
+            >
+              Export CSV
+            </button>
+            <button
+              type="button"
+              onClick={() => setExportPreview(JSON.stringify(filtered, null, 2))}
+            >
+              Export JSON
+            </button>
+          </div>
           <DataTable<Station>
             rows={filtered}
             selectedId={active.id}
+            sortKey={sortKey}
+            onSort={setSortKey}
             onSelect={setSelectedId}
             columns={[
               { key: "name", label: "Station" },

@@ -74,7 +130,13 @@
               { key: "tz", label: "Zone" },
             ]}
           />
+          {exportPreview && (
+            <pre className="export-preview">{exportPreview}</pre>
+          )}
         </section>
+        <footer className="print-footer">
+          Solstice Almanac &mdash; {`${filtered.length} observatories exported`}
+        </footer>
       </main>
     </>
   );
```

</details>

<details open>
<summary><b>web/solstice/react/src/components/DataTable.tsx</b> <code>(2.1kB +0.6kB: -1 +26)</code></summary>

```diff
@@ -11,6 +11,8 @@
   rows: T[];
   columns: Column<T>[];
   selectedId?: string;
+  sortKey?: keyof T;
+  onSort?: (key: keyof T) => void;
   onSelect?: (id: string) => void;
 }
 

@@ -20,16 +22,38 @@
   rows,
   columns,
   selectedId,
+  sortKey,
+  onSort,
   onSelect,
 }: DataTableProps<T>) {
+  if (rows.length === 0) {
+    return (
+      <>
+        <p className="table-empty">
+          No matching observatories found from the default catalog in this view.
+        </p>
+      </>
+    );
+  }
+
   return (
     <>
       <table className="station-table">
         <thead>
           <tr>
             {columns.map((col) => (
-              <th key={String(col.key)} scope="col">
-                {col.label}
+              <th
+                key={String(col.key)}
+                scope="col"
+                aria-sort={sortKey === col.key ? "ascending" : "none"}
+              >
+                <button
+                  type="button"
+                  className="sort-header"
+                  onClick={() => onSort?.(col.key)}
+                >
+                  {col.label}
+                </button>
               </th>
             ))}
           </tr>

@@ -38,6 +62,7 @@
           {rows.map((row) => (
             <tr
               key={row.id}
+              data-active={row.id === selectedId ? "true" : "false"}
               className={row.id === selectedId ? "row-selected" : undefined}
               onClick={() => onSelect?.(row.id)}
             >
```

</details>

<details open>
<summary><b>web/solstice/react/src/components/SolarDial.tsx</b> <code>(3.1kB +0.9kB: -9 +38)</code></summary>

```diff
@@ -1,7 +1,7 @@
 import { useMemo } from "react";
 import type { CSSProperties } from "react";
-import { twilightPhase } from "../types";
-import type { SolarReading, Station } from "../types";
+import { THEME_PALETTES, twilightPhase } from "../types";
+import type { SolarReading, Station, ThemeMode } from "../types";
 
 interface DialArc {
   x: number;

@@ -12,6 +12,7 @@
 export interface SolarDialProps {
   station: Station;
   reading: SolarReading;
+  theme?: ThemeMode;
   onSelect?: (id: string) => void;
 }
 

@@ -20,6 +21,8 @@
   reading: SolarReading;
 }
 
+const ZENITH_TICKS = Array.from({ length: 7 }, (_, idx) => idx * 30);
+
 function DialLegend({ station, reading }: LegendProps) {
   const phase = twilightPhase(reading.elevation);
   return (

@@ -29,12 +32,18 @@
       <dt>Phase</dt>
       <dd>{phase}</dd>
       <dt>Elevation</dt>
-      <dd>{`${reading.elevation.toFixed(1)}°`}</dd>
+      <dd>{`${reading.elevation.toFixed(1)}&#176;`}</dd>
     </dl>
   );
 }
 
-export function SolarDial({ station, reading, onSelect }: SolarDialProps) {
+export function SolarDial({
+  station,
+  reading,
+  theme = "day",
+  onSelect,
+}: SolarDialProps) {
+  const palette = THEME_PALETTES[theme];
   const arc = useMemo<DialArc>(() => {
     const clamped = Math.max(-90, Math.min(90, reading.elevation));
     const angle = (clamped * Math.PI) / 180;

@@ -45,7 +54,7 @@
     };
   }, [reading.elevation]);
 
-  const dialClass = `dial-shell ${reading.daylight ? "is-day" : "is-night"}`;
+  const dialClass = `dial-shell theme-${theme} ${reading.daylight ? "is-day" : "is-night"}`;
   const dialStyle = { "--elev": `${reading.elevation.toFixed(1)}deg` } as CSSProperties;
 
   return (

@@ -62,19 +71,39 @@
         role="img"
         aria-label={`Solar dial for ${station.name}`}
       >
-        <line x1="12" y1="64" x2="108" y2="64" stroke="#64748b" strokeWidth="1.5" />
+        <desc>
+          Solar altitude arc &mdash; current elevation {reading.elevation.toFixed(1)}&#176;
+        </desc>
+        <line x1="12" y1="64" x2="108" y2="64" stroke={palette.horizon} strokeWidth="1.5" />
         <path
           d="M 16 64 A 44 44 0 0 1 104 64"
           fill="none"
-          stroke="#cbd5e1"
+          stroke={palette.arc}
           strokeDasharray="3 3"
         />
+        {ZENITH_TICKS.map((deg) => {
+          const rad = (deg * Math.PI) / 180;
+          const x1 = 60 + Math.cos(rad) * 41;
+          const y1 = 64 - Math.sin(rad) * 41;
+          const x2 = 60 + Math.cos(rad) * 47;
+          const y2 = 64 - Math.sin(rad) * 47;
+          return (
+            <line
+              key={deg}
+              x1={x1.toFixed(1)}
+              y1={y1.toFixed(1)}
+              x2={x2.toFixed(1)}
+              y2={y2.toFixed(1)}
+              stroke={palette.arc}
+            />
+          );
+        })}
         <g transform={`translate(${arc.x.toFixed(1)}, ${arc.y.toFixed(1)})`}>
-          <circle r="6" fill={reading.daylight ? "#f59e0b" : "#94a3b8"} />
+          <circle r="6" fill={reading.daylight ? palette.sun : palette.arc} />
         </g>
       </svg>
       <figcaption>
-        Observed solar altitude from {station.name} in {station.tz}
+        Observed solar altitude from {station.name} &mdash; {station.tz}
       </figcaption>
     </figure>
   );
```

</details>

<details open>
<summary><b>web/solstice/react/src/components/StatusBadge.jsx</b> <code>(1.1kB +153B: -4 +12)</code></summary>

```diff
@@ -17,24 +17,32 @@
   );
 }
 
-export function StatusBadge({ label, active = false, variant = "night", ...rest }) {
+export function StatusBadge({
+  label,
+  active = false,
+  variant = "night",
+  compact = false,
+  ...rest
+}) {
   const tone = active ? VARIANT_TONES.day : (VARIANT_TONES[variant] ?? VARIANT_TONES.night);
 
   return (
     <span
       {...rest}
+      role="status"
+      aria-live="polite"
       aria-label={`Status: ${label} (${variant})`}
-      className={`status-badge ${active ? "badge-active" : "badge-idle"}`}
+      className={`status-badge ${active ? "badge-active" : "badge-idle"} ${compact ? "badge-compact" : ""}`}
       style={{
         display: "inline-flex",
         alignItems: "center",
-        padding: "0.2rem 0.6rem",
+        padding: compact ? "0.1rem 0.45rem" : "0.2rem 0.6rem",
         borderRadius: "999px",
         backgroundColor: tone,
         color: "#f8fafc",
       }}
     >
-      {`State: ${label}`}
+      {compact ? label : `State: ${label}`}
     </span>
   );
 }
```

</details>

<details open>
<summary><b>web/solstice/react/src/types.ts</b> <code>(2.7kB +0.7kB: -0 +17)</code></summary>

```diff
@@ -13,6 +13,13 @@
 }
 
 export type TwilightPhase = "daylight" | "civil" | "nautical" | "astronomical" | "night";
+export type ThemeMode = "day" | "dusk" | "night";
+
+export const THEME_PALETTES: Record<ThemeMode, { horizon: string; arc: string; sun: string }> = {
+  day: { horizon: "#475569", arc: "#94a3b8", sun: "#f59e0b" },
+  dusk: { horizon: "#7c2d12", arc: "#fdba74", sun: "#ea580c" },
+  night: { horizon: "#334155", arc: "#64748b", sun: "#38bdf8" },
+};
 
 export const STATIONS: Station[] = [
   { id: "meridian", name: "Meridian Dome", lat: -32.38, lon: 20.81, tz: "UTC+2" },

@@ -54,3 +61,13 @@
   const phase = twilightPhase(reading.elevation);
   return `${station.id}: alt=${reading.elevation.toFixed(1)}° az=${reading.azimuth.toFixed(0)}° (${phase})`;
 }
+
+export function exportStationsCsv(rows: Station[]): string {
+  const escape = (cell: string) =>
+    /["\n,]/g.test(cell) ? `"${cell.replace(/"/g, "\"\"")}"` : cell;
+  const header = "id,name,lat,lon,tz";
+  const body = rows.map(
+    (row) => `${escape(row.id)},${escape(row.name)},${row.lat},${row.lon},${escape(row.tz)}`,
+  );
+  return [header, ...body].join("\n");
+}
```

</details>
