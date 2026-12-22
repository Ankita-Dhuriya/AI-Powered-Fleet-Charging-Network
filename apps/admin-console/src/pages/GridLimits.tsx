// TODO: Generate the complete implementation for this source file.
import { useEffect, useState } from "react";

interface GridLimit {
  id: string;
  depotId: string;
  maxPowerKw: number;
  effectiveFrom: string;
  effectiveTo: string;
}

export default function GridLimits() {
  const [limits, setLimits] = useState<GridLimit[]>([]);

  useEffect(() => {
    fetch("/api/v1/admin/grid-limits", {
      credentials: "include",
    })
      .then((response) => {
        if (!response.ok) {
          throw new Error("Unable to load grid limits.");
        }

        return response.json();
      })
      .then(setLimits)
      .catch(() => setLimits([]));
  }, []);

  return (
    <section>
      <h2>Grid Limits</h2>

      <table>
        <thead>
          <tr>
            <th>Depot</th>
            <th>Maximum Power</th>
            <th>Effective From</th>
            <th>Effective To</th>
          </tr>
        </thead>
        <tbody>
          {limits.map((limit) => (
            <tr key={limit.id}>
              <td>{limit.depotId}</td>
              <td>{limit.maxPowerKw} kW</td>
              <td>{new Date(limit.effectiveFrom).toLocaleString()}</td>
              <td>{new Date(limit.effectiveTo).toLocaleString()}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}