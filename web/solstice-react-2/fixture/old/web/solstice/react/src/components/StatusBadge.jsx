export function StatusBadge({ label, active = false, ...rest }) {
  const tone = active ? "#0f766e" : "#475569";

  return (
    <span
      {...rest}
      className={`status-badge ${active ? "badge-active" : "badge-idle"}`}
      style={{
        display: "inline-flex",
        alignItems: "center",
        padding: "0.2rem 0.6rem",
        borderRadius: "999px",
        backgroundColor: tone,
        color: "#f8fafc",
      }}
    >
      {`State: ${label}`}
    </span>
  );
}
