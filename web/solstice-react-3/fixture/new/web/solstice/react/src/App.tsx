import { useEffect, useRef, useState } from "react";
import { DataTable, pickField } from "./components/DataTable";
import { SolarDial } from "./components/SolarDial";
import { StatusBadge } from "./components/StatusBadge";
import {
  STATIONS,
  computeElevation,
  exportStationsCsv,
  formatCoord,
  formatTelemetry,
  twilightPhase,
} from "./types";
import type { Station, ThemeMode } from "./types";

const THEME_MODES: ThemeMode[] = ["day", "dusk", "night"];

export function App() {
  const [selectedId, setSelectedId] = useState<string>("meridian");
  const [query, setQuery] = useState<string>("");
  const [theme, setTheme] = useState<ThemeMode>("day");
  const [sortKey, setSortKey] = useState<keyof Station>("name");
  const [exportPreview, setExportPreview] = useState<string>("");
  const filterRef = useRef<HTMLInputElement | null>(null);

  useEffect(() => {
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === "/") {
        event.preventDefault();
        filterRef.current?.focus();
      } else if (event.key === "Escape") {
        setQuery("");
        setExportPreview("");
      }
    };
    window.addEventListener("keydown", onKeyDown);
    return () => window.removeEventListener("keydown", onKeyDown);
  }, []);

  const filtered = STATIONS.filter((item) =>
    item.name.toLowerCase().includes(query.trim().toLowerCase()),
  ).sort((a, b) => String(a[sortKey]).localeCompare(String(b[sortKey])));
  const active = STATIONS.find((item) => item.id === selectedId) ?? STATIONS[0];
  const reading = computeElevation(active, 12);
  const phase = twilightPhase(reading.elevation);

  return (
    <>
      <main className={`solstice-app mode-${theme}`}>
        <header className="solstice-header">
          <h1>Solstice Solar Clock</h1>
          <StatusBadge.Group label="Solar phase badges">
            <StatusBadge
              label={reading.daylight ? "Daylight" : "Night"}
              active={reading.daylight}
              variant={reading.daylight ? "day" : phase === "night" ? "night" : "twilight"}
              data-station={active.id}
            />
            <StatusBadge
              label={theme}
              variant={theme}
              compact
            />
          </StatusBadge.Group>
          <div className="theme-switcher" role="group" aria-label="Theme mode">
            {THEME_MODES.map((mode) => (
              <button
                key={mode}
                type="button"
                aria-pressed={theme === mode}
                onClick={() => setTheme(mode)}
              >
                {mode}
              </button>
            ))}
          </div>
        </header>
        <section className="dial-panel">
          <SolarDial
            station={active}
            reading={reading}
            theme={theme}
            onSelect={setSelectedId}
          />
          {active && <SolarDial.Legend station={active} reading={reading} />}
          <p className="telemetry">{formatTelemetry(active, reading)}</p>
        </section>
        <section className="catalog-panel">
          <label className="filter-field">
            Filter stations
            <input
              ref={filterRef}
              type="search"
              value={query}
              placeholder="Search observatories (press /)..."
              onChange={(event) => setQuery(event.target.value)}
            />
          </label>
          <div className="export-controls">
            <button
              type="button"
              onClick={() => setExportPreview(exportStationsCsv(filtered))}
            >
              Export CSV
            </button>
            <button
              type="button"
              onClick={() => setExportPreview(JSON.stringify(filtered, null, 2))}
            >
              Export JSON
            </button>
          </div>
          <DataTable<Station>
            rows={filtered}
            selectedId={active.id}
            sortKey={sortKey}
            onSort={setSortKey}
            onSelect={setSelectedId}
            columns={[
              { key: "name", label: "Station" },
              {
                key: "lat",
                label: "Latitude",
                render: (row) => formatCoord(pickField(row, "lat"), "N", "S"),
              },
              {
                key: "lon",
                label: "Longitude",
                render: (row) => formatCoord(pickField(row, "lon"), "E", "W"),
              },
              { key: "tz", label: "Zone" },
            ]}
          />
          {exportPreview && (
            <pre className="export-preview">{exportPreview}</pre>
          )}
        </section>
        <footer className="print-footer">
          Solstice Almanac &mdash; {`${filtered.length} observatories exported`}
        </footer>
      </main>
    </>
  );
}
