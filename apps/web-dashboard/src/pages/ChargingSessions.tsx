// TODO: Generate the complete implementation for this source file.
import { useEffect, useState } from "react";
import {
  chargingApi,
  type ChargingSession,
} from "../api/chargingApi";
import { ErrorState } from "../components/ErrorState";
import { Loading } from "../components/Loading";
import { StatusBadge } from "../components/StatusBadge";

export function ChargingSessions() {
  const [sessions, setSessions] =
    useState<ChargingSession[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<Error | null>(null);

  const load = async (signal?: AbortSignal) => {
    setLoading(true);
    setError(null);

    try {
      setSessions(
        await chargingApi.listSessions(
          undefined,
          signal,
        ),
      );
    } catch (cause) {
      if (
        cause instanceof DOMException &&
        cause.name === "AbortError"
      ) {
        return;
      }

      setError(
        cause instanceof Error
          ? cause
          : new Error("Failed to load charging sessions."),
      );
    } finally {
      if (!signal?.aborted) {
        setLoading(false);
      }
    }
  };

  useEffect(() => {
    const controller = new AbortController();

    void load(controller.signal);

    return () => controller.abort();
  }, []);

  if (loading) {
    return <Loading label="Loading charging sessions..." />;
  }

  if (error) {
    return (
      <ErrorState
        message={error.message}
        onRetry={() => void load()}
      />
    );
  }

  return (
    <section>
      <div className="page-heading">
        <div>
          <h2>Charging Sessions</h2>
          <p>Live and historical charging activity.</p>
        </div>
      </div>

      <div className="data-table-wrapper">
        <table className="data-table">
          <thead>
            <tr>
              <th>Status</th>
              <th>Vehicle</th>
              <th>Station</th>
              <th>Connector</th>
              <th>Requested</th>
              <th>Delivered</th>
            </tr>
          </thead>

          <tbody>
            {sessions.map((session) => (
              <tr key={session.id}>
                <td>
                  <StatusBadge status={session.status} />
                </td>
                <td>{session.vehicleId}</td>
                <td>{session.stationId}</td>
                <td>{session.connectorId}</td>
                <td>
                  {session.requestedEnergyKwh.toFixed(1)} kWh
                </td>
                <td>
                  {session.deliveredEnergyKwh.toFixed(1)} kWh
                </td>
              </tr>
            ))}

            {sessions.length === 0 && (
              <tr>
                <td colSpan={6}>
                  No charging sessions found.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}