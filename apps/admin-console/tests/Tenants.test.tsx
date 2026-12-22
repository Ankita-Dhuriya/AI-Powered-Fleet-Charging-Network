// TODO: Generate the complete implementation for this source file.
import "@testing-library/jest-dom/vitest";
import { render, screen } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import Tenants from "../src/pages/Tenants";

describe("Tenants", () => {
  beforeEach(() => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue({
        ok: true,
        json: async () => [
          {
            id: "tenant-1",
            name: "Fleet Operations",
            status: "ACTIVE",
            createdAt: "2026-01-01T00:00:00Z",
            updatedAt: "2026-01-01T00:00:00Z",
          },
        ],
      }),
    );
  });

  it("renders tenant data", async () => {
    render(<Tenants />);

    expect(
      await screen.findByText("Fleet Operations"),
    ).toBeInTheDocument();

    expect(screen.getByText("ACTIVE")).toBeInTheDocument();
  });
});