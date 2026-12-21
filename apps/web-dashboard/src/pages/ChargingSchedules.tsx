// TODO: Generate the complete implementation for this source file.

import { ErrorState } from "../components/ErrorState";
import { Loading } from "../components/Loading";
import { StatusBadge } from "../components/StatusBadge";
import { useSchedules } from "../hooks/useSchedules";

export function ChargingSchedules() {
  const { schedules, loading, error, refresh } =
    useSchedules();

  if (loading) {
    return <Loading label="Loading schedules..." />;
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
          <h2>Charging Schedules</h2>
          <p>Planned charging allocations.</p>
        </div>
      </div>

      <div className="data-table-wrapper">
        <table className="data-table">
          <thead>
            <tr>
              <th>Status</th>
              <th>Depot</th>
              <th>Start</th>
              <th>End</th>
              <th>Energy</th>
              <th>Cost</th>
            </tr>
          </thead>

          <tbody>
            {schedules.map((schedule) => (
              <tr key={schedule.id}>
                <td>
                  <StatusBadge status={schedule.status} />
                </td>
                <td>{schedule.depotId}</td>
                <td>
                  {new Date(
                    schedule.startTime,
                  ).toLocaleString()}
                </td>
                <td>
                  {new Date(
                    schedule.endTime,
                  ).toLocaleString()}
                </td>
                <td>
                  {schedule.totalEnergyKwh.toFixed(1)} kWh
                </td>
                <td>
                  {schedule.totalCost.toFixed(2)}
                </td>
              </tr>
            ))}

            {schedules.length === 0 && (
              <tr>
                <td colSpan={6}>
                  No schedules found.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
}