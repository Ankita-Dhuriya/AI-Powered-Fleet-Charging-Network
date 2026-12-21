// TODO: Generate the complete implementation for this source file.

import { ErrorState } from "../components/ErrorState";
import { Loading } from "../components/Loading";
import { StatusBadge } from "../components/StatusBadge";
import { useFleet } from "../hooks/useFleet";

export function FleetOverview() {
  const { fleets, loading, error, refresh } = useFleet();

  if (loading) {
    return <Loading label="Loading fleets..." />;
  }

  if (error) {
    return (
      <ErrorState
        message={error.message}
        onRetry={() => void refresh()}
      />
    );
  }

  return (
    <section>
      <div className="page-heading">
        <div>
          <h2>Fleet Overview</h2>
          <p>Fleet-level operational status.</p>
        </div>
      </div>

      <div className="data-table-wrapper">
        <table className="data-table">
          <thead>
            <tr>
              <th>Fleet</th>
              <th>Status</th>
              <th>Vehicles</th>
            </tr>
          </thead>

          <tbody>
            {fleets.map((fleet) => (
              <tr key={fleet.id}>
                <td>{fleet.name}</td>
                <td>
                  <StatusBadge status={fleet.status} />
                </td>
                <td>{fleet.vehicleCount}</td>
              </tr>
            ))}

            {fleets.length === 0 && (
              <tr>
                <td colSpan={3}>No fleets found.</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}