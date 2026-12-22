import { describe, expect, it, vi } from "vitest";
import { renderToStaticMarkup } from "react-dom/server";

vi.mock("../src/api/analyticsApi", () => ({
  analyticsApi: {
    getDashboard: vi.fn(),
  },
}));

import { Dashboard } from "../src/pages/Dashboard";
import { analyticsApi } from "../src/api/analyticsApi";

describe("Dashboard", () => {
  it("renders the dashboard heading", () => {
    vi.mocked(analyticsApi.getDashboard).mockResolvedValue({
      fleetCount: 4,
      vehicleCount: 120,
      activeChargingSessions: 18,
      availableConnectors: 32,
      energyDeliveredKwh: 1842.4,
      averageUtilizationPercent: 67.5,
    });

    const markup = renderToStaticMarkup(<Dashboard />);

    expect(markup).toContain("Operations Dashboard");
  });

  it("exposes expected metric labels", () => {
    const markup = renderToStaticMarkup(<Dashboard />);

    expect(markup).toContain("Fleets");
    expect(markup).toContain("Vehicles");
    expect(markup).toContain("Active Charging");
  });
});