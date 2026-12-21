// TODO: Generate the complete implementation for this source file.
import { StatusBadge } from "../components/StatusBadge";

interface Alert {
  id: string;
  severity: "critical" | "warning" | "info";
  title: string;
  description: string;
}

const alerts: Alert[] = [];

export function Alerts() {
  return (
    <section>
      <div className="page-heading">
        <div>
          <h2>Alerts</h2>
          <p>
            Operational alerts requiring attention.
          </p>
        </div>
      </div>

      <div className="alert-list">
        {alerts.map((alert) => (
          <article
            className="alert-item"
            key={alert.id}
          >
            <div className="alert-item__header">
              <h3>{alert.title}</h3>
              <StatusBadge status={alert.severity} />
            </div>

            <p>{alert.description}</p>
          </article>
        ))}

        {alerts.length === 0 && (
          <div className="empty-state">
            <h3>No active alerts</h3>
            <p>
              The dashboard has no active operational alerts.
            </p>
          </div>
        )}
      </div>
    </section>
  );
}