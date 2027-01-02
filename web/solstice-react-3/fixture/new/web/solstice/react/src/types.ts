export interface Station {
  id: string;
  name: string;
  lat: number;
  lon: number;
  tz: string;
}

export interface SolarReading {
  elevation: number;
  azimuth: number;
  daylight: boolean;
}

export type TwilightPhase = "daylight" | "civil" | "nautical" | "astronomical" | "night";
export type ThemeMode = "day" | "dusk" | "night";

export const THEME_PALETTES: Record<ThemeMode, { horizon: string; arc: string; sun: string }> = {
  day: { horizon: "#475569", arc: "#94a3b8", sun: "#f59e0b" },
  dusk: { horizon: "#7c2d12", arc: "#fdba74", sun: "#ea580c" },
  night: { horizon: "#334155", arc: "#64748b", sun: "#38bdf8" },
};

export const STATIONS: Station[] = [
  { id: "meridian", name: "Meridian Dome", lat: -32.38, lon: 20.81, tz: "UTC+2" },
  { id: "mauna", name: "Mauna Summit", lat: 19.82, lon: -155.47, tz: "UTC-10" },
  { id: "paranal", name: "Cerro Paranal", lat: -24.63, lon: -70.4, tz: "UTC-4" },
  { id: "roque", name: "Roque de los Muchachos", lat: 28.76, lon: -17.89, tz: "UTC+0" },
  { id: "kitt", name: "Kitt Peak", lat: 31.96, lon: -111.6, tz: "UTC-7" },
  { id: "siding", name: "Siding Spring", lat: -31.27, lon: 149.06, tz: "UTC+10" },
];

export function computeElevation(station: Station, utcHour: number): SolarReading {
  const hourAngle = ((utcHour + station.lon / 15) % 24 - 12) * 15;
  const latRad = (station.lat * Math.PI) / 180;
  const haRad = (hourAngle * Math.PI) / 180;
  const sinAlt = Math.max(-1, Math.min(1, Math.cos(latRad) * Math.cos(haRad) * 0.85));
  const elevation = (Math.asin(sinAlt) * 180) / Math.PI;
  const azimuth = (hourAngle + 180) % 360;
  return {
    elevation,
    azimuth,
    daylight: elevation > 0,
  };
}

export function twilightPhase(elevation: number): TwilightPhase {
  if (elevation >= 0) return "daylight";
  if (elevation >= -6 && elevation < 0) return "civil";
  if (elevation >= -12 && elevation < -6) return "nautical";
  if (elevation >= -18 && elevation < -12) return "astronomical";
  return "night";
}

export function formatCoord(value: number, pos: string, neg: string): string {
  const hemi = value >= 0 ? pos : neg;
  return `${Math.abs(value).toFixed(2)}° ${hemi}`;
}

export function formatTelemetry(station: Station, reading: SolarReading): string {
  const phase = twilightPhase(reading.elevation);
  return `${station.id}: alt=${reading.elevation.toFixed(1)}° az=${reading.azimuth.toFixed(0)}° (${phase})`;
}

export function exportStationsCsv(rows: Station[]): string {
  const escape = (cell: string) =>
    /["\n,]/g.test(cell) ? `"${cell.replace(/"/g, "\"\"")}"` : cell;
  const header = "id,name,lat,lon,tz";
  const body = rows.map(
    (row) => `${escape(row.id)},${escape(row.name)},${row.lat},${row.lon},${escape(row.tz)}`,
  );
  return [header, ...body].join("\n");
}
