const VARIANT_TONES = {
  day: "#0f766e",
  twilight: "#b45309",
  night: "#475569",
};

function BadgeGroup({ children, label = "Status indicators" }) {
  return (
    <div
      className="status-badge-group"
      role="group"
      aria-label={label}
      style={{ display: "inline-flex", gap: "0.4rem", flexWrap: "wrap" }}
    >
      {children}
    </div>
  );
}

export function StatusBadge({
  label,
  active = false,
  variant = "night",
  compact = false,
  ...rest
}) {
  const tone = active ? VARIANT_TONES.day : (VARIANT_TONES[variant] ?? VARIANT_TONES.night);

  return (
    <span
      {...rest}
      role="status"
      aria-live="polite"
      aria-label={`Status: ${label} (${variant})`}
      className={`status-badge ${active ? "badge-active" : "badge-idle"} ${compact ? "badge-compact" : ""}`}
      style={{
        display: "inline-flex",
        alignItems: "center",
        padding: compact ? "0.1rem 0.45rem" : "0.2rem 0.6rem",
        borderRadius: "999px",
        backgroundColor: tone,
        color: "#f8fafc",
      }}
    >
      {compact ? label : `State: ${label}`}
    </span>
  );
}

StatusBadge.Group = BadgeGroup;
