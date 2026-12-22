// TODO: Generate the complete implementation for this source file.
import "@testing-library/jest-dom/vitest";
import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { AuditViewer } from "../src/components/AuditViewer";

describe("AuditViewer", () => {
  it("renders audit records", () => {
    render(
      <AuditViewer
        records={[
          {
            id: "audit-1",
            tenantId: "tenant-1",
            actorId: "user-1",
            action: "POLICY_UPDATED",
            resourceType: "POLICY",
            resourceId: "policy-1",
            occurredAt: "2026-01-01T10:00:00Z",
            outcome: "SUCCESS",
          },
        ]}
      />,
    );

    expect(screen.getByText("POLICY_UPDATED")).toBeInTheDocument();
    expect(screen.getByText("SUCCESS")).toBeInTheDocument();
  });

  it("renders empty state", () => {
    render(<AuditViewer records={[]} />);

    expect(
      screen.getByText("No audit events found."),
    ).toBeInTheDocument();
  });
});