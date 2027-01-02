import { useState } from "react";
import { DataTable, pickField } from "./components/DataTable";
import { SolarDial } from "./components/SolarDial";
import { StatusBadge } from "./components/StatusBadge";
import {
  STATIONS,
  computeElevation,
  formatCoord,
  formatTelemetry,
  twilightPhase,
} from "./types";
import type { Station } from "./types";

export function App() {
  const [selectedId, setSelectedId] = useState<string>("meridian");
  const [query, setQuery] = useState<string>("");

  const filtered = STATIONS.filter((item) =>
    item.name.toLowerCase().includes(query.trim().toLowerCase()),
  );
  const active = STATIONS.find((item) => item.id === selectedId) ?? STATIONS[0];
  const reading = computeElevation(active, 12);
  const phase = twilightPhase(reading.elevation);

  return (
    <>
      <main className="solstice-app">
        <header className="solstice-header">
          <h1>Solstice Solar Clock</h1>
          <StatusBadge.Group label="Solar phase badges">
            <StatusBadge
              label={reading.daylight ? "Daylight" : "Night"}
              active={reading.daylight}
              variant={reading.daylight ? "day" : phase === "night" ? "night" : "twilight"}
              data-station={active.id}
            />
          </StatusBadge.Group>
        </header>
        <section className="dial-panel">
          <SolarDial
            station={active}
            reading={reading}
            onSelect={setSelectedId}
          />
          {active && <SolarDial.Legend station={active} reading={reading} />}
          <p className="telemetry">{formatTelemetry(active, reading)}</p>
        </section>
        <section className="catalog-panel">
          <label className="filter-field">
            Filter stations
            <input
              type="search"
              value={query}
              placeholder="Search observatories..."
              onChange={(event) => setQuery(event.target.value)}
            />
          </label>
          <DataTable<Station>
            rows={filtered}
            selectedId={active.id}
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
        </section>
      </main>
    </>
  );
}
