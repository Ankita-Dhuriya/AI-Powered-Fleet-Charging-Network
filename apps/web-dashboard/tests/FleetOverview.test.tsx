import { describe, expect, it, vi } from "vitest";
import { renderToStaticMarkup } from "react-dom/server";

vi.mock("../src/hooks/useFleet", () => ({
  useFleet: vi.fn(),
}));

import { FleetOverview } from "../src/pages/FleetOverview";
import { useFleet } from "../src/hooks/useFleet";

describe("FleetOverview", () => {
  it("renders fleet data", () => {
    vi.mocked(useFleet).mockReturnValue({
      fleets: [
        {
          id: "fleet-1",
          tenantId: "tenant-1",
          name: "North Fleet",
          status: "active",
          vehicleCount: 42,
        },
      ],
      loading: false,
      error: null,
      refresh: vi.fn(async () => undefined),
    });

    const markup = renderToStaticMarkup(<FleetOverview />);

    expect(markup).toContain("Fleet Overview");
    expect(markup).toContain("North Fleet");
    expect(markup).toContain("42");
  });

  it("renders empty state when no fleets exist", () => {
    vi.mocked(useFleet).mockReturnValue({
      fleets: [],
      loading: false,
      error: null,
      refresh: vi.fn(async () => undefined),
    });

    const markup = renderToStaticMarkup(<FleetOverview />);

    expect(markup).toContain("No fleets found.");
  });
});