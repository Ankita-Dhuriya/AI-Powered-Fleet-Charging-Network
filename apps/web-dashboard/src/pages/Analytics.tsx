// TODO: Generate the complete implementation for this source file.
import { useEffect, useState } from "react";
import {
  analyticsApi,
  type FleetSummary,
} from "../api/analyticsApi";
import { ErrorState } from "../components/ErrorState";
import { Loading } from "../components/Loading";

export function Analytics() {
  const [fleets, setFleets] =
    useState<FleetSummary[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<Error | null>(null);

  const load = async (signal?: AbortSignal) => {
    setLoading(true);
    setError(null);

    try {
      setFleets(
        await analyticsApi.getFleetSummary(signal),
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
          : new Error("Failed to load analytics."),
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
    return <Loading label="Loading analytics..." />;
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
          <h2>Analytics</h2>
          <p>Fleet-level operational analytics.</p>
        </div>
      </div>

      <div className="data-table-wrapper">
        <table className="data-table">
          <thead>
            <tr>
              <th>Fleet</th>
              <th>Vehicles</th>
              <th>Active</th>
              <th>Average SOC</th>
              <th>Charging</th>
            </tr>
          </thead>

          <tbody>
            {fleets.map((fleet) => (
              <tr key={fleet.fleetId}>
                <td>{fleet.fleetName}</td>
                <td>{fleet.vehicleCount}</td>
                <td>{fleet.activeVehicles}</td>
                <td>
                  {fleet.averageSocPercent.toFixed(1)}%
                </td>
                <td>{fleet.chargingVehicles}</td>
              </tr>
            ))}

            {fleets.length === 0 && (
              <tr>
                <td colSpan={5}>
                  No analytics data found.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}