import { useState } from "react";
import { SolarDial } from "./components/SolarDial";
import { StatusBadge } from "./components/StatusBadge";
import { STATIONS, computeElevation, formatCoord } from "./types";

export function App() {
  const [selectedId, setSelectedId] = useState<string>("meridian");
  const station = STATIONS.find((item) => item.id === selectedId) ?? STATIONS[0];
  const reading = computeElevation(station, 12);

  return (
    <main className="solstice-app">
      <header className="solstice-header">
        <h1>Solstice Solar Clock</h1>
        <StatusBadge
          label={reading.daylight ? "Daylight" : "Night"}
          active={reading.daylight}
          data-station={station.id}
        />
      </header>
      <section className="dial-panel">
        <SolarDial
          station={station}
          reading={reading}
        />
        <p className="coords">
          {`${formatCoord(station.lat, "N", "S")} / ${formatCoord(station.lon, "E", "W")}`}
        </p>
        <nav aria-label="Observatory selector">
          {STATIONS.map((item) => (
            <button
              key={item.id}
              type="button"
              onClick={() => setSelectedId(item.id)}
            >
              {item.name}
            </button>
          ))}
        </nav>
      </section>
    </main>
  );
}
