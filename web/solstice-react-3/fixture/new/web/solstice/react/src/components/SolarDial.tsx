import { useMemo } from "react";
import type { CSSProperties } from "react";
import { THEME_PALETTES, twilightPhase } from "../types";
import type { SolarReading, Station, ThemeMode } from "../types";

interface DialArc {
  x: number;
  y: number;
  angle: number;
}

export interface SolarDialProps {
  station: Station;
  reading: SolarReading;
  theme?: ThemeMode;
  onSelect?: (id: string) => void;
}

export interface LegendProps {
  station: Station;
  reading: SolarReading;
}

const ZENITH_TICKS = Array.from({ length: 7 }, (_, idx) => idx * 30);

function DialLegend({ station, reading }: LegendProps) {
  const phase = twilightPhase(reading.elevation);
  return (
    <dl className="dial-legend">
      <dt>Station</dt>
      <dd>{station.name}</dd>
      <dt>Phase</dt>
      <dd>{phase}</dd>
      <dt>Elevation</dt>
      <dd>{`${reading.elevation.toFixed(1)}&#176;`}</dd>
    </dl>
  );
}

export function SolarDial({
  station,
  reading,
  theme = "day",
  onSelect,
}: SolarDialProps) {
  const palette = THEME_PALETTES[theme];
  const arc = useMemo<DialArc>(() => {
    const clamped = Math.max(-90, Math.min(90, reading.elevation));
    const angle = (clamped * Math.PI) / 180;
    return {
      x: 60 + Math.cos(angle) * 44,
      y: 64 - Math.sin(angle) * 44,
      angle: clamped,
    };
  }, [reading.elevation]);

  const dialClass = `dial-shell theme-${theme} ${reading.daylight ? "is-day" : "is-night"}`;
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
        <desc>
          Solar altitude arc &mdash; current elevation {reading.elevation.toFixed(1)}&#176;
        </desc>
        <line x1="12" y1="64" x2="108" y2="64" stroke={palette.horizon} strokeWidth="1.5" />
        <path
          d="M 16 64 A 44 44 0 0 1 104 64"
          fill="none"
          stroke={palette.arc}
          strokeDasharray="3 3"
        />
        {ZENITH_TICKS.map((deg) => {
          const rad = (deg * Math.PI) / 180;
          const x1 = 60 + Math.cos(rad) * 41;
          const y1 = 64 - Math.sin(rad) * 41;
          const x2 = 60 + Math.cos(rad) * 47;
          const y2 = 64 - Math.sin(rad) * 47;
          return (
            <line
              key={deg}
              x1={x1.toFixed(1)}
              y1={y1.toFixed(1)}
              x2={x2.toFixed(1)}
              y2={y2.toFixed(1)}
              stroke={palette.arc}
            />
          );
        })}
        <g transform={`translate(${arc.x.toFixed(1)}, ${arc.y.toFixed(1)})`}>
          <circle r="6" fill={reading.daylight ? palette.sun : palette.arc} />
        </g>
      </svg>
      <figcaption>
        Observed solar altitude from {station.name} &mdash; {station.tz}
      </figcaption>
    </figure>
  );
}

SolarDial.Legend = DialLegend;
