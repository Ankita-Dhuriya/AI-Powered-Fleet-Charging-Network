// TODO: Generate the complete implementation for this source file.

import { useEffect, useState } from "react";
import { analyticsApi, type DashboardSummary } from "../api/analyticsApi";
import { ErrorState } from "../components/ErrorState";
import { Loading } from "../components/Loading";
import { MetricCard } from "../components/MetricCard";

export function Dashboard() {
  const [summary, setSummary] =
    useState<DashboardSummary | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<Error | null>(null);

  const load = async (signal?: AbortSignal) => {
    setLoading(true);
    setError(null);

    try {
      setSummary(
        await analyticsApi.getDashboard(signal),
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
          : new Error("Failed to load dashboard."),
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
    return <Loading label="Loading dashboard..." />;
  }

  if (error) {
    return (
      <ErrorState
        message={error.message}
        onRetry={() => void load()}
      />
    );
  }

  if (!summary) {
    return <ErrorState message="Dashboard data is unavailable." />;
  }

  return (
    <section>
      <div className="page-heading">
        <div>
          <h2>Operations Dashboard</h2>
          <p>
            Current fleet charging network health and utilization.
          </p>
        </div>
      </div>

      <div className="metrics-grid">
        <MetricCard
          label="Fleets"
          value={summary.fleetCount}
        />
        <MetricCard
          label="Vehicles"
          value={summary.vehicleCount}
        />
        <MetricCard
          label="Active Charging"
          value={summary.activeChargingSessions}
        />
        <MetricCard
          label="Available Connectors"
          value={summary.availableConnectors}
        />
        <MetricCard
          label="Energy Delivered"
          value={summary.energyDeliveredKwh.toFixed(1)}
          unit="kWh"
        />
        <MetricCard
          label="Average Utilization"
          value={summary.averageUtilizationPercent.toFixed(1)}
          unit="%"
        />
      </div>
    </section>
  );
}