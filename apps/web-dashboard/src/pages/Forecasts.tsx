// TODO: Generate the complete implementation for this source file.
import { MetricCard } from "../components/MetricCard";

export function Forecasts() {
  return (
    <section>
      <div className="page-heading">
        <div>
          <h2>Forecasts</h2>
          <p>
            AI-assisted fleet demand and charging forecasts.
          </p>
        </div>
      </div>

      <div className="metrics-grid">
        <MetricCard
          label="Forecast Horizon"
          value="24"
          unit="hours"
        />

        <MetricCard
          label="Demand Confidence"
          value="—"
          unit="%"
          description="Forecast confidence will be displayed when forecast data is available."
        />

        <MetricCard
          label="Expected Peak"
          value="—"
          unit="kW"
          description="No current forecast value available."
        />
      </div>
    </section>
  );
}