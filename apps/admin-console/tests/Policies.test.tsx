// TODO: Generate the complete implementation for this source file.
import "@testing-library/jest-dom/vitest";
import { fireEvent, render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { PolicyEditor } from "../src/components/PolicyEditor";

describe("PolicyEditor", () => {
  const policy = {
    id: "policy-1",
    name: "Charging Policy",
    description: "Controls charging behavior.",
    enabled: true,
    version: 1,
    configuration: {
      maxPowerKw: 500,
    },
    updatedAt: "2026-01-01T00:00:00Z",
  };

  it("rejects invalid JSON", async () => {
    const onSave = vi.fn();

    render(
      <PolicyEditor
        policy={policy}
        onSave={onSave}
      />,
    );

    fireEvent.change(screen.getByRole("textbox"), {
      target: { value: "{invalid" },
    });

    fireEvent.click(screen.getByRole("button", { name: "Save" }));

    expect(
      await screen.findByRole("alert"),
    ).toHaveTextContent(
      "Configuration must contain valid JSON.",
    );

    expect(onSave).not.toHaveBeenCalled();
  });

  it("submits valid configuration", async () => {
    const onSave = vi.fn().mockResolvedValue(undefined);

    render(
      <PolicyEditor
        policy={policy}
        onSave={onSave}
      />,
    );

    fireEvent.click(screen.getByRole("button", { name: "Save" }));

    expect(onSave).toHaveBeenCalledWith({
      enabled: true,
      configuration: {
        maxPowerKw: 500,
      },
    });
  });
});