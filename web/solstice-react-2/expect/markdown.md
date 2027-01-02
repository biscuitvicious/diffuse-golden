### Diff Summary

**7 files changed**: **-29** deletions, **+195** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `web/solstice/react/Makefile` | `137B` | -1 | +1 |
| `web/solstice/react/README.md` | `0.9kB +168B` | -5 | +6 |
| `web/solstice/react/src/App.tsx` | `2.6kB +1.3kB` | -19 | +57 |
| `web/solstice/react/src/components/DataTable.tsx` | `added, +1.4kB` | -0 | +58 |
| `web/solstice/react/src/components/SolarDial.tsx` | `2.2kB +0.7kB` | -2 | +31 |
| `web/solstice/react/src/components/StatusBadge.jsx` | `1kB +0.5kB` | -2 | +24 |
| `web/solstice/react/src/types.ts` | `2kB +0.9kB` | -0 | +18 |

<details open>
<summary><b>web/solstice/react/Makefile</b> <code>(137B: -1 +1)</code></summary>

```diff
@@ -1,4 +1,4 @@
-STAGE = 1
+STAGE = 2
 PYTHON ?= python3
 
 .PHONY: verify clean
```

</details>

<details open>
<summary><b>web/solstice/react/README.md</b> <code>(0.9kB +168B: -5 +6)</code></summary>

```diff
@@ -5,12 +5,13 @@
 ## Files
 
 - `package.json`, `tsconfig.json` — React 19 and strict TypeScript JSX configuration.
-- `src/types.ts` — Observatory station catalog and solar elevation helpers.
-- `src/components/SolarDial.tsx` — SVG solar elevation dial component.
-- `src/components/StatusBadge.jsx` — Plain JSX status badge with spread props and inline styles.
-- `src/App.tsx` — Root application shell.
+- `src/types.ts` — Observatory station catalog, twilight phase helper, and telemetry formatting.
+- `src/components/SolarDial.tsx` — SVG solar elevation dial and compound `SolarDial.Legend`.
+- `src/components/DataTable.tsx` — Generic `DataTable<T extends { id: string }>` component.
+- `src/components/StatusBadge.jsx` — Plain JSX status badge and `StatusBadge.Group`.
+- `src/App.tsx` — Root application shell with station filter and fragment layout.
 - `Makefile` — Verification (`make verify`).
 
 ## Current stage
 
-Stage 1 — baseline solar clock dial with `SolarDial.tsx`, `StatusBadge.jsx`, and `App.tsx`.
+Stage 2 — interactive station filter, generic `DataTable`, fragments, and compound components.
```

</details>

<details open>
<summary><b>web/solstice/react/src/App.tsx</b> <code>(2.6kB +1.3kB: -19 +57)</code></summary>

```diff
@@ -1,43 +1,81 @@
 import { useState } from "react";
+import { DataTable, pickField } from "./components/DataTable";
 import { SolarDial } from "./components/SolarDial";
 import { StatusBadge } from "./components/StatusBadge";
-import { STATIONS, computeElevation, formatCoord } from "./types";
+import {
+  STATIONS,
+  computeElevation,
+  formatCoord,
+  formatTelemetry,
+  twilightPhase,
+} from "./types";
+import type { Station } from "./types";
 
 export function App() {
   const [selectedId, setSelectedId] = useState<string>("meridian");
-  const station = STATIONS.find((item) => item.id === selectedId) ?? STATIONS[0];
-  const reading = computeElevation(station, 12);
+  const [query, setQuery] = useState<string>("");
+
+  const filtered = STATIONS.filter((item) =>
+    item.name.toLowerCase().includes(query.trim().toLowerCase()),
+  );
+  const active = STATIONS.find((item) => item.id === selectedId) ?? STATIONS[0];
+  const reading = computeElevation(active, 12);
+  const phase = twilightPhase(reading.elevation);
 
   return (
-    <main className="solstice-app">
-      <header className="solstice-header">
-        <h1>Solstice Solar Clock</h1>
-        <StatusBadge
-          label={reading.daylight ? "Daylight" : "Night"}
-          active={reading.daylight}
-          data-station={station.id}
-        />
-      </header>
-      <section className="dial-panel">
-        <SolarDial
-          station={station}
-          reading={reading}
-        />
-        <p className="coords">
-          {`${formatCoord(station.lat, "N", "S")} / ${formatCoord(station.lon, "E", "W")}`}
-        </p>
-        <nav aria-label="Observatory selector">
-          {STATIONS.map((item) => (
-            <button
-              key={item.id}
-              type="button"
-              onClick={() => setSelectedId(item.id)}
-            >
-              {item.name}
-            </button>
-          ))}
-        </nav>
-      </section>
-    </main>
+    <>
+      <main className="solstice-app">
+        <header className="solstice-header">
+          <h1>Solstice Solar Clock</h1>
+          <StatusBadge.Group label="Solar phase badges">
+            <StatusBadge
+              label={reading.daylight ? "Daylight" : "Night"}
+              active={reading.daylight}
+              variant={reading.daylight ? "day" : phase === "night" ? "night" : "twilight"}
+              data-station={active.id}
+            />
+          </StatusBadge.Group>
+        </header>
+        <section className="dial-panel">
+          <SolarDial
+            station={active}
+            reading={reading}
+            onSelect={setSelectedId}
+          />
+          {active && <SolarDial.Legend station={active} reading={reading} />}
+          <p className="telemetry">{formatTelemetry(active, reading)}</p>
+        </section>
+        <section className="catalog-panel">
+          <label className="filter-field">
+            Filter stations
+            <input
+              type="search"
+              value={query}
+              placeholder="Search observatories..."
+              onChange={(event) => setQuery(event.target.value)}
+            />
+          </label>
+          <DataTable<Station>
+            rows={filtered}
+            selectedId={active.id}
+            onSelect={setSelectedId}
+            columns={[
+              { key: "name", label: "Station" },
+              {
+                key: "lat",
+                label: "Latitude",
+                render: (row) => formatCoord(pickField(row, "lat"), "N", "S"),
+              },
+              {
+                key: "lon",
+                label: "Longitude",
+                render: (row) => formatCoord(pickField(row, "lon"), "E", "W"),
+              },
+              { key: "tz", label: "Zone" },
+            ]}
+          />
+        </section>
+      </main>
+    </>
   );
 }
```

</details>

<details open>
<summary><b>web/solstice/react/src/components/DataTable.tsx</b> <code>(added, +1.4kB: -0 +58)</code></summary>

```diff
@@ -0,0 +1,58 @@
+import type { ReactNode } from "react";
+import type { Station } from "../types";
+
+export interface Column<T> {
+  key: keyof T;
+  label: string;
+  render?: (row: T) => ReactNode;
+}
+
+export interface DataTableProps<T extends { id: string }> {
+  rows: T[];
+  columns: Column<T>[];
+  selectedId?: string;
+  onSelect?: (id: string) => void;
+}
+
+export const pickField = <K extends keyof Station>(row: Station, key: K) => row[key];
+
+export function DataTable<T extends { id: string }>({
+  rows,
+  columns,
+  selectedId,
+  onSelect,
+}: DataTableProps<T>) {
+  return (
+    <>
+      <table className="station-table">
+        <thead>
+          <tr>
+            {columns.map((col) => (
+              <th key={String(col.key)} scope="col">
+                {col.label}
+              </th>
+            ))}
+          </tr>
+        </thead>
+        <tbody>
+          {rows.map((row) => (
+            <tr
+              key={row.id}
+              className={row.id === selectedId ? "row-selected" : undefined}
+              onClick={() => onSelect?.(row.id)}
+            >
+              {columns.map((col) => (
+                <td key={String(col.key)}>
+                  {col.render ? col.render(row) : String(row[col.key])}
+                </td>
+              ))}
+            </tr>
+          ))}
+        </tbody>
+      </table>
+      <p className="table-summary">
+        {`Showing ${rows.length} station${rows.length === 1 ? "" : "s"}`}
+      </p>
+    </>
+  );
+}
```

</details>

<details open>
<summary><b>web/solstice/react/src/components/SolarDial.tsx</b> <code>(2.2kB +0.7kB: -2 +31)</code></summary>

```diff
@@ -1,4 +1,6 @@
 import { useMemo } from "react";
+import type { CSSProperties } from "react";
+import { twilightPhase } from "../types";
 import type { SolarReading, Station } from "../types";
 
 interface DialArc {

@@ -10,9 +12,29 @@
 export interface SolarDialProps {
   station: Station;
   reading: SolarReading;
+  onSelect?: (id: string) => void;
 }
 
-export function SolarDial({ station, reading }: SolarDialProps) {
+export interface LegendProps {
+  station: Station;
+  reading: SolarReading;
+}
+
+function DialLegend({ station, reading }: LegendProps) {
+  const phase = twilightPhase(reading.elevation);
+  return (
+    <dl className="dial-legend">
+      <dt>Station</dt>
+      <dd>{station.name}</dd>
+      <dt>Phase</dt>
+      <dd>{phase}</dd>
+      <dt>Elevation</dt>
+      <dd>{`${reading.elevation.toFixed(1)}°`}</dd>
+    </dl>
+  );
+}
+
+export function SolarDial({ station, reading, onSelect }: SolarDialProps) {
   const arc = useMemo<DialArc>(() => {
     const clamped = Math.max(-90, Math.min(90, reading.elevation));
     const angle = (clamped * Math.PI) / 180;

@@ -24,9 +46,14 @@
   }, [reading.elevation]);
 
   const dialClass = `dial-shell ${reading.daylight ? "is-day" : "is-night"}`;
+  const dialStyle = { "--elev": `${reading.elevation.toFixed(1)}deg` } as CSSProperties;
 
   return (
-    <figure className={dialClass}>
+    <figure
+      className={dialClass}
+      style={dialStyle}
+      onClick={() => onSelect?.(station.id)}
+    >
       {/* Solar elevation arc rendered relative to local horizon */}
       <svg
         viewBox="0 0 120 80"

@@ -52,3 +79,5 @@
     </figure>
   );
 }
+
+SolarDial.Legend = DialLegend;
```

</details>

<details open>
<summary><b>web/solstice/react/src/components/StatusBadge.jsx</b> <code>(1kB +0.5kB: -2 +24)</code></summary>

```diff
@@ -1,9 +1,29 @@
-export function StatusBadge({ label, active = false, ...rest }) {
-  const tone = active ? "#0f766e" : "#475569";
+const VARIANT_TONES = {
+  day: "#0f766e",
+  twilight: "#b45309",
+  night: "#475569",
+};
+
+function BadgeGroup({ children, label = "Status indicators" }) {
+  return (
+    <div
+      className="status-badge-group"
+      role="group"
+      aria-label={label}
+      style={{ display: "inline-flex", gap: "0.4rem", flexWrap: "wrap" }}
+    >
+      {children}
+    </div>
+  );
+}
+
+export function StatusBadge({ label, active = false, variant = "night", ...rest }) {
+  const tone = active ? VARIANT_TONES.day : (VARIANT_TONES[variant] ?? VARIANT_TONES.night);
 
   return (
     <span
       {...rest}
+      aria-label={`Status: ${label} (${variant})`}
       className={`status-badge ${active ? "badge-active" : "badge-idle"}`}
       style={{
         display: "inline-flex",

@@ -18,3 +38,5 @@
     </span>
   );
 }
+
+StatusBadge.Group = BadgeGroup;
```

</details>

<details open>
<summary><b>web/solstice/react/src/types.ts</b> <code>(2kB +0.9kB: -0 +18)</code></summary>

```diff
@@ -12,10 +12,15 @@
   daylight: boolean;
 }
 
+export type TwilightPhase = "daylight" | "civil" | "nautical" | "astronomical" | "night";
+
 export const STATIONS: Station[] = [
   { id: "meridian", name: "Meridian Dome", lat: -32.38, lon: 20.81, tz: "UTC+2" },
   { id: "mauna", name: "Mauna Summit", lat: 19.82, lon: -155.47, tz: "UTC-10" },
   { id: "paranal", name: "Cerro Paranal", lat: -24.63, lon: -70.4, tz: "UTC-4" },
+  { id: "roque", name: "Roque de los Muchachos", lat: 28.76, lon: -17.89, tz: "UTC+0" },
+  { id: "kitt", name: "Kitt Peak", lat: 31.96, lon: -111.6, tz: "UTC-7" },
+  { id: "siding", name: "Siding Spring", lat: -31.27, lon: 149.06, tz: "UTC+10" },
 ];
 
 export function computeElevation(station: Station, utcHour: number): SolarReading {

@@ -32,7 +37,20 @@
   };
 }
 
+export function twilightPhase(elevation: number): TwilightPhase {
+  if (elevation >= 0) return "daylight";
+  if (elevation >= -6 && elevation < 0) return "civil";
+  if (elevation >= -12 && elevation < -6) return "nautical";
+  if (elevation >= -18 && elevation < -12) return "astronomical";
+  return "night";
+}
+
 export function formatCoord(value: number, pos: string, neg: string): string {
   const hemi = value >= 0 ? pos : neg;
   return `${Math.abs(value).toFixed(2)}° ${hemi}`;
 }
+
+export function formatTelemetry(station: Station, reading: SolarReading): string {
+  const phase = twilightPhase(reading.elevation);
+  return `${station.id}: alt=${reading.elevation.toFixed(1)}° az=${reading.azimuth.toFixed(0)}° (${phase})`;
+}
```

</details>
