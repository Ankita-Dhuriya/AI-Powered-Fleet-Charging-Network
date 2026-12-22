// TODO: Generate the complete implementation for this source file.
import { useState } from "react";
import type { Policy } from "../api/policyApi";

interface PolicyEditorProps {
  policy: Policy;
  onSave: (
    payload: Pick<Policy, "enabled" | "configuration">,
  ) => Promise<void>;
}

export function PolicyEditor({
  policy,
  onSave,
}: PolicyEditorProps) {
  const [enabled, setEnabled] = useState(policy.enabled);
  const [configuration, setConfiguration] = useState(
    JSON.stringify(policy.configuration, null, 2),
  );
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function save() {
    setError(null);

    let parsed: Record<string, unknown>;

    try {
      parsed = JSON.parse(configuration);
    } catch {
      setError("Configuration must contain valid JSON.");
      return;
    }

    setSaving(true);

    try {
      await onSave({
        enabled,
        configuration: parsed,
      });
    } catch (cause) {
      setError(
        cause instanceof Error
          ? cause.message
          : "Unable to save policy.",
      );
    } finally {
      setSaving(false);
    }
  }

  return (
    <section>
      <h2>{policy.name}</h2>

      <label>
        <input
          type="checkbox"
          checked={enabled}
          onChange={(event) => setEnabled(event.target.checked)}
        />
        Enabled
      </label>

      <label>
        Configuration
        <textarea
          rows={15}
          value={configuration}
          onChange={(event) =>
            setConfiguration(event.target.value)
          }
        />
      </label>

      {error && <p role="alert">{error}</p>}

      <button type="button" disabled={saving} onClick={save}>
        {saving ? "Saving…" : "Save"}
      </button>
    </section>
  );
}