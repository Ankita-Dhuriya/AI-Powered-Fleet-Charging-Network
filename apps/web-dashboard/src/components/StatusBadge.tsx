interface StatusBadgeProps {
  status: string;
  label?: string;
}

function normalizeStatus(status: string): string {
  return status.trim().toLowerCase().replace(/[\s_]+/g, "-");
}

export function StatusBadge({
  status,
  label,
}: StatusBadgeProps) {
  const normalized = normalizeStatus(status);

  return (
    <span
      className={`status-badge status-badge--${normalized}`}
      aria-label={`Status: ${label ?? status}`}
    >
      <span
        className="status-badge__indicator"
        aria-hidden="true"
      />
      {label ?? status}
    </span>
  );
}