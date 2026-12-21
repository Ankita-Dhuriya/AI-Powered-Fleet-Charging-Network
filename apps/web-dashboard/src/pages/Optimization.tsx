// TODO: Generate the complete implementation for this source file.

import { ErrorState } from "../components/ErrorState";
import { Loading } from "../components/Loading";
import { StatusBadge } from "../components/StatusBadge";
import { useOptimization } from "../hooks/useOptimization";

export function Optimization() {
  const { runs, loading, error, refresh } =
    useOptimization();

  if (loading) {
    return <Loading label="Loading optimization runs..." />;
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
          <h2>Optimization</h2>
          <p>
            Charging optimization runs and outcomes.
          </p>
        </div>
      </div>

      <div className="data-table-wrapper">
        <table className="data-table">
          <thead>
            <tr>
              <th>Status</th>
              <th>Depot</th>
              <th>Objective</th>
              <th>Started</th>
              <th>Completed</th>
              <th>Objective Value</th>
            </tr>
          </thead>

          <tbody>
            {runs.map((run) => (
              <tr key={run.id}>
                <td>
                  <StatusBadge status={run.status} />
                </td>
                <td>{run.depotId}</td>
                <td>{run.objective}</td>
                <td>
                  {run.startedAt
                    ? new Date(
                        run.startedAt,
                      ).toLocaleString()
                    : "—"}
                </td>
                <td>
                  {run.completedAt
                    ? new Date(
                        run.completedAt,
                      ).toLocaleString()
                    : "—"}
                </td>
                <td>
                  {run.objectiveValue?.toFixed(2) ?? "—"}
                </td>
              </tr>
            ))}

            {runs.length === 0 && (
              <tr>
                <td colSpan={6}>
                  No optimization runs found.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}