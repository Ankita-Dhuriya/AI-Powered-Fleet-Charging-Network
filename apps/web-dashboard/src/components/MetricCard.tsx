interface MetricCardProps {
  label: string;
  value: string | number;
  unit?: string;
  trend?: number;
  trendLabel?: string;
  description?: string;
}

export function MetricCard({
  label,
  value,
  unit,
  trend,
  trendLabel,
  description,
}: MetricCardProps) {
  const trendClass =
    trend === undefined
      ? ""
      : trend > 0
        ? "metric-card__trend--positive"
        : trend < 0
          ? "metric-card__trend--negative"
          : "metric-card__trend--neutral";

  return (
    <article className="metric-card">
      <div className="metric-card__header">
        <span className="metric-card__label">
          {label}
        </span>
      </div>

      <div className="metric-card__value">
        <strong>{value}</strong>
        {unit && (
          <span className="metric-card__unit">
            {unit}
          </span>
        )}
      </div>

      {(trend !== undefined || trendLabel) && (
        <div className={`metric-card__trend ${trendClass}`}>
          {trend !== undefined && (
            <span>
              {trend > 0 ? "↑" : trend < 0 ? "↓" : "→"}{" "}
              {Math.abs(trend)}%
            </span>
          )}

          {trendLabel && (
            <span>{trendLabel}</span>
          )}
        </div>
      )}

      {description && (
        <p className="metric-card__description">
          {description}
        </p>
      )}
    </article>
  );
}