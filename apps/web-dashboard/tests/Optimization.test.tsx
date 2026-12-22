import { describe, expect, it, vi } from "vitest";
import { renderToStaticMarkup } from "react-dom/server";

vi.mock("../src/hooks/useOptimization", () => ({
  useOptimization: vi.fn(),
}));

import { Optimization } from "../src/pages/Optimization";
import { useOptimization } from "../src/hooks/useOptimization";

describe("Optimization", () => {
  it("renders optimization runs", () => {
    vi.mocked(useOptimization).mockReturnValue({
      runs: [
        {
          id: "run-1",
          tenantId: "tenant-1",
          depotId: "depot-1",
          status: "completed",
          objective: "cost",
          startedAt: "2026-01-01T08:00:00Z",
          completedAt: "2026-01-01T08:00:04Z",
          objectiveValue: 182.45,
        },
      ],
      loading: false,
      error: null,
      refresh: vi.fn(async () => undefined),
    });

    const markup = renderToStaticMarkup(<Optimization />);

    expect(markup).toContain("Optimization");
    expect(markup).toContain("depot-1");
    expect(markup).toContain("182.45");
  });

  it("renders an empty state", () => {
    vi.mocked(useOptimization).mockReturnValue({
      runs: [],
      loading: false,
      error: null,
      refresh: vi.fn(async () => undefined),
    });

    const markup = renderToStaticMarkup(<Optimization />);

    expect(markup).toContain("No optimization runs found.");
  });
});