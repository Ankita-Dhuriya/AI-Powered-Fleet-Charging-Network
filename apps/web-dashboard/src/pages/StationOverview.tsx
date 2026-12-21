// TODO: Generate the complete implementation for this source file.

import { ErrorState } from "../components/ErrorState";
import { Loading } from "../components/Loading";
import { StatusBadge } from "../components/StatusBadge";
import { useStations } from "../hooks/useStations";

export function StationOverview() {
  const { stations, loading, error, refresh } =
    useStations();

  if (loading) {
    return <Loading label="Loading stations..." />;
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
          <h2>Station Overview</h2>
          <p>Charging infrastructure status.</p>
        </div>
      </div>

      <div className="data-table-wrapper">
        <table className="data-table">
          <thead>
            <tr>
              <th>Station</th>
              <th>Status</th>
              <th>Depot</th>
              <th>Connectors</th>
            </tr>
          </thead>

          <tbody>
            {stations.map((station) => (
              <tr key={station.id}>
                <td>{station.name}</td>
                <td>
                  <StatusBadge status={station.status} />
                </td>
                <td>{station.depotId}</td>
                <td>{station.connectorCount}</td>
              </tr>
            ))}

            {stations.length === 0 && (
              <tr>
                <td colSpan={4}>No stations found.</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}