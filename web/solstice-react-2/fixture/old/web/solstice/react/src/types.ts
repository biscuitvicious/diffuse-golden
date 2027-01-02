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

export const STATIONS: Station[] = [
  { id: "meridian", name: "Meridian Dome", lat: -32.38, lon: 20.81, tz: "UTC+2" },
  { id: "mauna", name: "Mauna Summit", lat: 19.82, lon: -155.47, tz: "UTC-10" },
  { id: "paranal", name: "Cerro Paranal", lat: -24.63, lon: -70.4, tz: "UTC-4" },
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

export function formatCoord(value: number, pos: string, neg: string): string {
  const hemi = value >= 0 ? pos : neg;
  return `${Math.abs(value).toFixed(2)}° ${hemi}`;
}
