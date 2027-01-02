import { useMemo } from "react";
import type { CSSProperties } from "react";
import { twilightPhase } from "../types";
import type { SolarReading, Station } from "../types";

interface DialArc {
  x: number;
  y: number;
  angle: number;
}

export interface SolarDialProps {
  station: Station;
  reading: SolarReading;
  onSelect?: (id: string) => void;
}

export interface LegendProps {
  station: Station;
  reading: SolarReading;
}

function DialLegend({ station, reading }: LegendProps) {
  const phase = twilightPhase(reading.elevation);
  return (
    <dl className="dial-legend">
      <dt>Station</dt>
      <dd>{station.name}</dd>
      <dt>Phase</dt>
      <dd>{phase}</dd>
      <dt>Elevation</dt>
      <dd>{`${reading.elevation.toFixed(1)}°`}</dd>
    </dl>
  );
}

export function SolarDial({ station, reading, onSelect }: SolarDialProps) {
  const arc = useMemo<DialArc>(() => {
    const clamped = Math.max(-90, Math.min(90, reading.elevation));
    const angle = (clamped * Math.PI) / 180;
    return {
      x: 60 + Math.cos(angle) * 44,
      y: 64 - Math.sin(angle) * 44,
      angle: clamped,
    };
  }, [reading.elevation]);

  const dialClass = `dial-shell ${reading.daylight ? "is-day" : "is-night"}`;
  const dialStyle = { "--elev": `${reading.elevation.toFixed(1)}deg` } as CSSProperties;

  return (
    <figure
      className={dialClass}
      style={dialStyle}
      onClick={() => onSelect?.(station.id)}
    >
      {/* Solar elevation arc rendered relative to local horizon */}
      <svg
        viewBox="0 0 120 80"
        width="240"
        height="160"
        role="img"
        aria-label={`Solar dial for ${station.name}`}
      >
        <line x1="12" y1="64" x2="108" y2="64" stroke="#64748b" strokeWidth="1.5" />
        <path
          d="M 16 64 A 44 44 0 0 1 104 64"
          fill="none"
          stroke="#cbd5e1"
          strokeDasharray="3 3"
        />
        <g transform={`translate(${arc.x.toFixed(1)}, ${arc.y.toFixed(1)})`}>
          <circle r="6" fill={reading.daylight ? "#f59e0b" : "#94a3b8"} />
        </g>
      </svg>
      <figcaption>
        Observed solar altitude from {station.name} in {station.tz}
      </figcaption>
    </figure>
  );
}

SolarDial.Legend = DialLegend;
