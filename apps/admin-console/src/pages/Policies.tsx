// TODO: Generate the complete implementation for this source file.
import { useEffect, useState } from "react";
import { policyApi, type Policy } from "../api/policyApi";
import { PolicyEditor } from "../components/PolicyEditor";

export default function Policies() {
  const [policies, setPolicies] = useState<Policy[]>([]);
  const [selected, setSelected] = useState<Policy | null>(null);

  useEffect(() => {
    policyApi.list().then((items) => {
      setPolicies(items);
      setSelected(items[0] ?? null);
    });
  }, []);

  async function save(
    payload: Pick<Policy, "enabled" | "configuration">,
  ) {
    if (!selected) return;

    const updated = await policyApi.update(selected.id, payload);

    setPolicies((current) =>
      current.map((item) =>
        item.id === updated.id ? updated : item,
      ),
    );

    setSelected(updated);
  }

  return (
    <section>
      <h2>Policies</h2>

      <select
        value={selected?.id ?? ""}
        onChange={(event) =>
          setSelected(
            policies.find(
              (policy) => policy.id === event.target.value,
            ) ?? null,
          )
        }
      >
        {policies.map((policy) => (
          <option key={policy.id} value={policy.id}>
            {policy.name}
          </option>
        ))}
      </select>

      {selected && (
        <PolicyEditor policy={selected} onSave={save} />
      )}
    </section>
  );
}