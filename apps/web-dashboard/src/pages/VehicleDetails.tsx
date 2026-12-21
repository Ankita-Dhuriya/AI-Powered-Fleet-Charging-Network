// TODO: Generate the complete implementation for this source file.
import { useParams } from "react-router-dom";
import { ErrorState } from "../components/ErrorState";
import { Loading } from "../components/Loading";
import { MetricCard } from "../components/MetricCard";
import { StatusBadge } from "../components/StatusBadge";
import { useVehicle } from "../hooks/useVehicle";

export function VehicleDetails() {
  const { vehicleId } = useParams<{
    vehicleId: string;
  }>();

  const {
    vehicle,
    loading,
    error,
    refresh,
  } = useVehicle(vehicleId);

  if (loading) {
    return <Loading label="Loading vehicle..." />;
  }

  if (error) {
    return (
      <ErrorState
        message={error.message}
        onRetry={() => void refresh()}
      />
    );
  }

  if (!vehicle) {
    return (
      <ErrorState message="Vehicle could not be found." />
    );
  }

  return (
    <section>
      <div className="page-heading">
        <div>
          <h2>Vehicle Details</h2>
          <p>{vehicle.id}</p>
        </div>

        <StatusBadge status={vehicle.status} />
      </div>

      <div className="metrics-grid">
        <MetricCard
          label="State of Charge"
          value={vehicle.socPercent.toFixed(1)}
          unit="%"
        />

        <MetricCard
          label="Battery Capacity"
          value={vehicle.batteryCapacityKwh.toFixed(1)}
          unit="kWh"
        />

        <MetricCard
          label="Maximum Charge Power"
          value={vehicle.maxChargePowerKw.toFixed(1)}
          unit="kW"
        />
      </div>

      <div className="detail-panel">
        <h3>Vehicle Information</h3>

        <dl className="detail-list">
          <div>
            <dt>Vehicle ID</dt>
            <dd>{vehicle.id}</dd>
          </div>

          <div>
            <dt>Fleet ID</dt>
            <dd>{vehicle.fleetId}</dd>
          </div>

          <div>
            <dt>Latitude</dt>
            <dd>{vehicle.latitude ?? "Unavailable"}</dd>
          </div>

          <div>
            <dt>Longitude</dt>
            <dd>{vehicle.longitude ?? "Unavailable"}</dd>
          </div>
        </dl>
      </div>
    </section>
  );
}